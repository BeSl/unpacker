package com.yourcompany.v8unpack.service;

import com.yourcompany.v8unpack.model.*;
import com.yourcompany.v8unpack.util.FileUtils;
import com.yourcompany.v8unpack.util.MemoryUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для парсинга файлов 1С:Предприятия
 * 
 * Этот сервис отвечает за парсинг файлов 1С и создание объектной модели.
 */
public class ParseService {
    
    // private static final int CHUNK_SIZE = 1024;
    
    /**
     * Распарсить файл 1С и создать объектную модель
     * @param filePath путь к файлу 1С для парсинга
     * @return объект V8File с распарсенной структурой
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public V8File parse(String filePath) throws IOException {
        // Читаем файл в массив байтов
        byte[] data = FileUtils.readFileToByteArray(filePath);
        return parse(data);
    }
    
    /**
     * Распарсить файл 1С из массива байтов и создать объектную модель
     * @param data массив байтов файла 1С для парсинга
     * @return объект V8File с распарсенной структурой
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public V8File parse(byte[] data) throws IOException {
        if (data == null || data.length == 0) {
            throw new IOException("Данные файла пусты");
        }
        
        // Проверяем, является ли файл файлом 1С V8
        if (!V8File.isV8File(data)) {
            throw new IOException("Файл не является файлом 1С V8");
        }
        
        V8File v8File = new V8File();
        
        // Парсим заголовок файла
        parseFileHeader(data, v8File);
        
        // Парсим адреса элементов
        List<ElementAddress> elemAddrs = parseElementAddresses(data, v8File.getHeader());
        v8File.setElemsAddrs(elemAddrs);
        
        // Парсим элементы
        List<V8Element> elements = parseElements(data, elemAddrs);
        v8File.setElements(elements);
        
        return v8File;
    }
    
    /**
     * Распарсить заголовок файла
     * @param data данные файла
     * @param v8File объект V8File для заполнения
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private void parseFileHeader(byte[] data, V8File v8File) throws IOException {
        if (data.length < FileHeader.getSize()) {
            throw new IOException("Недостаточно данных для заголовка файла");
        }
        
        FileHeader header = new FileHeader();
        int offset = 0;
        
        // Считываем поля заголовка
        header.setNextPageAddr(MemoryUtils.byteArrayToInt(data, offset));
        offset += 4;
        
        header.setPageSize(MemoryUtils.byteArrayToInt(data, offset));
        offset += 4;
        
        header.setStorageVersion(MemoryUtils.byteArrayToInt(data, offset));
        offset += 4;
        
        header.setReserved(MemoryUtils.byteArrayToInt(data, offset));
        
        v8File.setHeader(header);
    }
    
    /**
     * Распарсить адреса элементов
     * @param data данные файла
     * @param fileHeader заголовок файла
     * @return список адресов элементов
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private List<ElementAddress> parseElementAddresses(byte[] data, FileHeader fileHeader) throws IOException {
        List<ElementAddress> elemAddrs = new ArrayList<>();
        
        // Адрес блока адресов элементов
        int blockAddr = FileHeader.getSize();
        
        // Читаем заголовок блока адресов
        // Заголовок 1С — текстовый: "dddddddd pppppppp 7fffffff[ ]\r\n"
        Header hdr = scanAndParseHeader(data, blockAddr, Math.min(data.length, blockAddr + 4096));
        if (hdr == null) {
            throw new IOException("Не найден корректный заголовок блока адресов элементов");
        }
        // Реальный размер страницы и данных блока адресов
        // int pageSize = hdr.pageSize; // при необходимости используем далее для навигации по страницам
        int blockSize = hdr.dataSize;
        
        // Начало данных сразу после строки заголовка
        int dataStartAddr = hdr.lineEnd;
        
        // Читаем адреса элементов
        int addrOffset = dataStartAddr;
        while (addrOffset + ElementAddress.getSize() <= data.length && 
               addrOffset < dataStartAddr + blockSize) {
            
            ElementAddress elemAddr = new ElementAddress();
            
            elemAddr.setElemHeaderAddr(MemoryUtils.byteArrayToInt(data, addrOffset));
            addrOffset += 4;
            
            elemAddr.setElemDataAddr(MemoryUtils.byteArrayToInt(data, addrOffset));
            addrOffset += 4;
            
            elemAddr.setFfSignature(MemoryUtils.byteArrayToInt(data, addrOffset));
            addrOffset += 4;
            
            // Проверяем сигнатуру
            if (elemAddr.getFfSignature() != FileHeader.FF_SIGNATURE) {
                break; // Достигли конца списка адресов
            }
            
            elemAddrs.add(elemAddr);
        }
        
        return elemAddrs;
    }

    // --- Вспомогательные методы разбора текстового заголовка блока ---
    private static class Header {
        int dataSize;
        @SuppressWarnings("unused") int pageSize;
        @SuppressWarnings("unused") int nextPage;
        int lineEnd; // позиция после CRLF
    }

    private Header scanAndParseHeader(byte[] data, int from, int to) {
        int end = Math.min(data.length, Math.max(from, to));
        for (int i = Math.max(0, from); i + 27 < end; i++) {
            if (isHex8(data, i) && isSpace(data, i + 8) && isHex8(data, i + 9) && isSpace(data, i + 17)) {
                int pos = i + 18;
                if (pos + 8 <= data.length && matches7fffffff(data, pos)) {
                    int crlf = pos + 8;
                    if (crlf < data.length && isSpace(data, crlf)) crlf++;
                    if (crlf + 1 < data.length && data[crlf] == '\r' && data[crlf + 1] == '\n') {
                        return parseHeaderAt(data, i, crlf + 2);
                    }
                }
            }
        }
        return null;
    }

    private Header parseHeaderAt(byte[] data, int offset, int lineEnd) {
        try {
            int d = parseHex8(data, offset);
            int p = parseHex8(data, offset + 9);
            int n = parseHex8(data, offset + 18);
            Header h = new Header();
            h.dataSize = d;
            h.pageSize = p;
            h.nextPage = n;
            h.lineEnd = lineEnd;
            return h;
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

    private boolean matches7fffffff(byte[] data, int pos) {
        if (pos + 8 > data.length) return false;
        final String s = "7fffffff";
        for (int i = 0; i < 8; i++) {
            if (Character.toLowerCase((char) data[pos + i]) != s.charAt(i)) return false;
        }
        return true;
    }

    private int parseHex8(byte[] data, int pos) {
        int val = 0;
        for (int i = 0; i < 8; i++) {
            int c = Character.toLowerCase((char) data[pos + i]);
            int d;
            if (c >= '0' && c <= '9') d = c - '0';
            else if (c >= 'a' && c <= 'f') d = 10 + (c - 'a');
            else throw new IllegalArgumentException();
            val = (val << 4) | d;
        }
        return val;
    }
    
    /**
     * Распарсить элементы файла
     * @param data данные файла
     * @param elemAddrs адреса элементов
     * @return список элементов
     * @throws IOException если произошла ошибка ввода-вывода
     */
    private List<V8Element> parseElements(byte[] data, List<ElementAddress> elemAddrs) throws IOException {
        List<V8Element> elements = new ArrayList<>();
        
        for (ElementAddress addr : elemAddrs) {
            V8Element element = new V8Element();
            
        // Читаем заголовок элемента по алгоритму V8: ReadBlockData
        int headerAddr = addr.getElemHeaderAddr();
        if (headerAddr >= 0 && headerAddr < data.length) {
            byte[] headerData = com.yourcompany.v8unpack.util.V8BlockReader.readBlockData(data, headerAddr);
            element.setHeader(headerData);
        }
            
        // Читаем данные элемента
        int dataAddr = addr.getElemDataAddr();
        if (dataAddr == FileHeader.FF_SIGNATURE) {
            element.setData(new byte[0]);
        } else if (dataAddr >= 0 && dataAddr < data.length) {
            byte[] elemData = com.yourcompany.v8unpack.util.V8BlockReader.readBlockData(data, dataAddr);
            element.setData(elemData);
        }
            
            elements.add(element);
        }
        
        return elements;
    }
}