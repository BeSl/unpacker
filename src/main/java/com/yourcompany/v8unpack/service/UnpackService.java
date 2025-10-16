package com.yourcompany.v8unpack.service;

import com.yourcompany.v8unpack.model.*;
import com.yourcompany.v8unpack.util.FileUtils;
// import com.yourcompany.v8unpack.util.MemoryUtils;

import java.io.IOException;
import java.util.zip.DataFormatException;

/**
 * Сервис для распаковки файлов 1С:Предприятия
 * 
 * Этот сервис отвечает за распаковку файлов 1С (.cf, .epf, .erf и др.) в
 * отдельные компоненты, такие как модули, формы, макеты и т.д.
 */
public class UnpackService {
    
    private InflateService inflateService;
    private ParseService parseService;
    
    /**
     * Конструктор по умолчанию
     */
    public UnpackService() {
        this.inflateService = new InflateService();
        this.parseService = new ParseService();
    }
    
    /**
     * Распаковать файл 1С
     * @param filePath путь к файлу 1С для распаковки
     * @return объект V8File с распакованной структурой
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public V8File unpack(String filePath) throws IOException {
        // Читаем файл в массив байтов
        byte[] data = FileUtils.readFileToByteArray(filePath);
        return unpack(data);
    }
    
    /**
     * Распаковать файл 1С из массива байтов
     * @param data массив байтов файла 1С для распаковки
     * @return объект V8File с распакованной структурой
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public V8File unpack(byte[] data) throws IOException {
        if (data == null || data.length == 0) {
            throw new IOException("Данные файла пусты");
        }
        
        // Проверяем, является ли файл файлом 1С V8
        if (!V8File.isV8File(data)) {
            throw new IOException("Файл не является файлом 1С V8");
        }
        
        // Парсим файл
        V8File v8File = parseService.parse(data);
        
        // Распаковываем данные элементов
        unpackElements(v8File);
        
        return v8File;
    }
    
    /**
     * Распаковать данные элементов
     * @param v8File объект V8File
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private void unpackElements(V8File v8File) throws IOException {
        for (V8Element element : v8File.getElements()) {
            try {
                // Проверяем, являются ли данные сжатыми
                byte[] data = element.getData();
                if (data != null && data.length > 0) {
                    // Пытаемся распаковать данные
                    byte[] uncompressedData = inflateService.inflate(data);
                    
                    // Проверяем, является ли распакованный файл V8 файлом
                    if (V8File.isV8File(uncompressedData)) {
                        element.setV8File(true);
                        // Рекурсивно распаковываем вложенный файл
                        V8File nestedFile = unpack(uncompressedData);
                        element.setUnpackedData(nestedFile);
                    } else {
                        // Просто устанавливаем распакованные данные
                        element.setData(uncompressedData);
                    }
                }
            } catch (DataFormatException e) {
                // Если не удалось распаковать, оставляем данные как есть
                // Это может быть несжатый файл или файл с другим форматом
                element.setV8File(false);
            }
        }
    }
    
    /**
     * Распаковать файл 1С в директорию
     * @param inputFilePath путь к файлу 1С для распаковки
     * @param outputDirPath путь к директории для распаковки
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public void unpackToDirectory(String inputFilePath, String outputDirPath) throws IOException {
        // Создаем директорию, если она не существует
        FileUtils.createDirectory(outputDirPath);
        
        // Распаковываем файл
        V8File v8File = unpack(inputFilePath);
        
        // Если элементы распарсились — сохраняем как обычно
        if (v8File.getElementCount() > 0) {
            saveElementsToDirectory(v8File, outputDirPath);
            return;
        }
        
        // Фолбэк: постранично извлечь блоки по текстовым заголовкам 1С
        byte[] fileBytes = FileUtils.readFileToByteArray(inputFilePath);
        dumpBlocksFallback(fileBytes, outputDirPath);
    }
    
    /**
     * Сохранить элементы в директорию
     * @param v8File объект V8File
     * @param outputDirPath путь к директории для сохранения
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private void saveElementsToDirectory(V8File v8File, String outputDirPath) throws IOException {
        for (V8Element element : v8File.getElements()) {
            String elementName = element.getElementName();
            if (elementName == null || elementName.isEmpty()) {
                elementName = "element_" + System.currentTimeMillis();
            }
            
            if (element.isV8File()) {
                // Сохраняем вложенный файл как директорию
                String nestedDirPath = outputDirPath + "/" + elementName;
                FileUtils.createDirectory(nestedDirPath);
                saveElementsToDirectory(element.getUnpackedData(), nestedDirPath);
            } else {
                // Сохраняем данные элемента как файл
                String elementFilePath = outputDirPath + "/" + elementName;
                FileUtils.writeByteArrayToFile(elementFilePath, element.getData());
            }
        }
    }

    // --- Fallback block extractor for simple cases (text headers + raw data) ---
    private void dumpBlocksFallback(byte[] data, String outDir) throws IOException {
        int pos = 0;
        int limit = data.length;
        int blockIndex = 0;
        while (pos < limit) {
            int headerPos = findHeader(data, pos, Math.min(limit, pos + 1_000_000));
            if (headerPos < 0) break;
            HeaderParseResult hdr = parseHeader(data, headerPos);
            if (hdr == null) { pos = headerPos + 1; continue; }
            int dataStart = hdr.lineEnd;
            int dataEnd = Math.min(limit, dataStart + hdr.dataSize);
            // validate expected next header position to reduce false positives inside payload
            int expectedNext = dataStart + hdr.dataSize;
            if (expectedNext + 27 <= limit) {
                int probe = findHeader(data, expectedNext, expectedNext + 28);
                if (probe != expectedNext) { pos = headerPos + 1; continue; }
            }
            if (dataStart > limit) break;
            byte[] block = new byte[Math.max(0, dataEnd - dataStart)];
            if (block.length > 0) System.arraycopy(data, dataStart, block, 0, block.length);
            String baseName = String.format("block_%04d", blockIndex++);
            FileUtils.writeByteArrayToFile(outDir + "/" + baseName + ".bin", block);
            // Попробуем распаковать как raw DEFLATE
            try {
                byte[] und = inflateService.inflate(block);
                if (und != null && und.length > 0) {
                    FileUtils.writeByteArrayToFile(outDir + "/" + baseName + ".und", und);
                }
            } catch (Exception ignore) {
                // оставляем как есть
            }
            pos = dataEnd;
        }
    }
    
    private static class HeaderParseResult {
        int dataSize;
        @SuppressWarnings("unused") int pageSize;
        @SuppressWarnings("unused") int nextPage;
        int lineEnd; // позиция после CRLF
    }
    
    private int findHeader(byte[] data, int from, int to) {
        int end = Math.min(to, data.length);
        for (int i = Math.max(0, from); i + 27 < end; i++) {
            if (isHex8(data, i) && isSpace(data, i + 8) && isHex8(data, i + 9) && isSpace(data, i + 17)) {
                int pos = i + 18;
                if (matches7fffffff(data, pos)) {
                    int crlf = pos + 8;
                    if (crlf < data.length && isSpace(data, crlf)) crlf++;
                    if (crlf + 1 < data.length && data[crlf] == '\r' && data[crlf + 1] == '\n') {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    private boolean matches7fffffff(byte[] data, int pos) {
        if (pos + 8 > data.length) return false;
        final String s = "7fffffff";
        for (int i = 0; i < 8; i++) {
            if (Character.toLowerCase((char) data[pos + i]) != s.charAt(i)) return false;
        }
        return true;
    }
    
    private HeaderParseResult parseHeader(byte[] data, int offset) {
        try {
            String h1 = readAscii(data, offset, 8);
            String h2 = readAscii(data, offset + 9, 8);
            String h3 = readAscii(data, offset + 18, 8);
            int pos = offset + 26;
            if (pos < data.length && isSpace(data, pos)) pos++;
            if (!(pos + 1 < data.length && data[pos] == '\r' && data[pos + 1] == '\n')) return null;
            HeaderParseResult r = new HeaderParseResult();
            r.dataSize = Integer.parseInt(h1, 16);
            r.pageSize = Integer.parseInt(h2, 16);
            r.nextPage = Integer.parseInt(h3, 16);
            r.lineEnd = pos + 2;
            if (!"7fffffff".equals(h3)) return null;
            if (r.pageSize < 256 || r.pageSize > (1 << 20) || (r.pageSize % 256) != 0) return null;
            if (r.dataSize < 0 || r.dataSize > r.pageSize) return null;
            return r;
        } catch (Exception e) {
            return null;
        }
    }
    
    private boolean isHex8(byte[] data, int pos) {
        if (pos + 8 > data.length) return false;
        for (int i = 0; i < 8; i++) {
            char ch = Character.toLowerCase((char) data[pos + i]);
            if (!((ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'f'))) return false;
        }
        return true;
    }
    
    private boolean isSpace(byte[] data, int pos) {
        return pos < data.length && data[pos] == 0x20;
    }
    
    private String readAscii(byte[] data, int pos, int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len && pos + i < data.length; i++) {
            sb.append((char) data[pos + i]);
        }
        return sb.toString().trim().toLowerCase();
    }
}