package com.yourcompany.v8unpack.model;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Представление элемента файла 1С:Предприятия
 * 
 * Этот класс содержит информацию об отдельном элементе файла 1С, таком как
 * модуль, форма, макет и т.д.
 */
public class V8Element {
    // Заголовок элемента
    private byte[] header;
    
    // Размер заголовка элемента
    private int headerSize;
    
    // Данные элемента
    private byte[] data;
    
    // Размер данных элемента
    private int dataSize;
    
    // Распакованные данные
    private V8File unpackedData;
    
    // Является ли файлом V8
    private boolean isV8File;
    
    // Требуется ли распаковка
    private boolean needUnpack;
    
    /**
     * Конструктор по умолчанию
     */
    public V8Element() {
        this.header = new byte[0];
        this.headerSize = 0;
        this.data = new byte[0];
        this.dataSize = 0;
        this.unpackedData = new V8File();
        this.isV8File = false;
        this.needUnpack = false;
    }
    
    /**
     * Конструктор с параметрами
     * @param header заголовок элемента
     * @param data данные элемента
     */
    public V8Element(byte[] header, byte[] data) {
        this.header = header != null ? Arrays.copyOf(header, header.length) : new byte[0];
        this.headerSize = this.header.length;
        this.data = data != null ? Arrays.copyOf(data, data.length) : new byte[0];
        this.dataSize = this.data.length;
        this.unpackedData = new V8File();
        this.isV8File = false;
        this.needUnpack = false;
    }
    
    /**
     * Получить заголовок элемента
     * @return заголовок элемента
     */
    public byte[] getHeader() {
        return header != null ? Arrays.copyOf(header, header.length) : new byte[0];
    }
    
    /**
     * Установить заголовок элемента
     * @param header заголовок элемента
     */
    public void setHeader(byte[] header) {
        this.header = header != null ? Arrays.copyOf(header, header.length) : new byte[0];
        this.headerSize = this.header.length;
    }
    
    /**
     * Получить размер заголовка элемента
     * @return размер заголовка элемента
     */
    public int getHeaderSize() {
        return headerSize;
    }
    
    /**
     * Установить размер заголовка элемента
     * @param headerSize размер заголовка элемента
     */
    public void setHeaderSize(int headerSize) {
        this.headerSize = headerSize;
    }
    
    /**
     * Получить данные элемента
     * @return данные элемента
     */
    public byte[] getData() {
        return data != null ? Arrays.copyOf(data, data.length) : new byte[0];
    }
    
    /**
     * Установить данные элемента
     * @param data данные элемента
     */
    public void setData(byte[] data) {
        this.data = data != null ? Arrays.copyOf(data, data.length) : new byte[0];
        this.dataSize = this.data.length;
    }
    
    /**
     * Получить размер данных элемента
     * @return размер данных элемента
     */
    public int getDataSize() {
        return dataSize;
    }
    
    /**
     * Установить размер данных элемента
     * @param dataSize размер данных элемента
     */
    public void setDataSize(int dataSize) {
        this.dataSize = dataSize;
    }
    
    /**
     * Получить распакованные данные
     * @return распакованные данные
     */
    public V8File getUnpackedData() {
        return unpackedData;
    }
    
    /**
     * Установить распакованные данные
     * @param unpackedData распакованные данные
     */
    public void setUnpackedData(V8File unpackedData) {
        this.unpackedData = unpackedData;
    }
    
    /**
     * Проверить, является ли файлом V8
     * @return true, если является файлом V8, иначе false
     */
    public boolean isV8File() {
        return isV8File;
    }
    
    /**
     * Установить, является ли файлом V8
     * @param isV8File true, если является файлом V8, иначе false
     */
    public void setV8File(boolean isV8File) {
        this.isV8File = isV8File;
    }
    
    /**
     * Проверить, требуется ли распаковка
     * @return true, если требуется распаковка, иначе false
     */
    public boolean isNeedUnpack() {
        return needUnpack;
    }
    
    /**
     * Установить, требуется ли распаковка
     * @param needUnpack true, если требуется распаковка, иначе false
     */
    public void setNeedUnpack(boolean needUnpack) {
        this.needUnpack = needUnpack;
    }
    
    /**
     * Получить размер заголовка элемента
     * @return размер заголовка элемента в байтах
     */
    public static int getHeaderBeginSize() {
        return 8 + 8 + 4; // date_creation (8) + date_modification (8) + res (4) = 20 байт
    }
    
    /**
     * Получить имя элемента из заголовка
     * @return имя элемента
     */
    public String getElementName() {
        if (header == null || header.length < getHeaderBeginSize()) {
            return "";
        }
        int pos = getHeaderBeginSize();
        ByteArrayOutputStream nameBytes = new ByteArrayOutputStream();
        // Читаем UTF-16LE до двойного нулевого символа (0x0000 0x0000)
        boolean lastWasZeroWide = false;
        while (pos + 1 < header.length) {
            int lo = header[pos] & 0xFF;
            int hi = header[pos + 1] & 0xFF;
            pos += 2;
            if (lo == 0 && hi == 0) {
                if (lastWasZeroWide) {
                    // встретили 0x0000 дважды подряд — терминатор
                    break;
                } else {
                    // первый нулевой wide, возможный конец — запомним и продолжим, чтобы подтвердить двойной ноль
                    lastWasZeroWide = true;
                    continue;
                }
            }
            lastWasZeroWide = false;
            nameBytes.write(lo);
            nameBytes.write(hi);
        }
        return new String(nameBytes.toByteArray(), StandardCharsets.UTF_16LE).trim();
    }
    
    /**
     * Установить имя элемента в заголовке
     * @param name имя элемента
     */
    public void setElementName(String name) {
        if (name == null) {
            name = "";
        }
        
        // Вычисляем новый размер заголовка
        int headerBeginSize = getHeaderBeginSize();
        int newNameSize = headerBeginSize + name.length() * 2 + 4; // +4 для завершающих нулей
        
        // Создаем новый заголовок
        byte[] newHeader = new byte[newNameSize];
        
        // Копируем существующий заголовок или создаем новый
        if (header != null && header.length > 0) {
            int copyLength = Math.min(headerBeginSize, header.length);
            System.arraycopy(header, 0, newHeader, 0, copyLength);
        }
        
        // Заполняем имя элемента
        for (int i = 0; i < name.length(); i++) {
            int pos = headerBeginSize + i * 2;
            if (pos < newHeader.length) {
                newHeader[pos] = (byte) name.charAt(i);
            }
            // Следующий байт остается 0 (Unicode)
            if (pos + 1 < newHeader.length) {
                newHeader[pos + 1] = 0;
            }
        }
        
        // Завершающие нули (4 байта)
        int endPos = headerBeginSize + name.length() * 2;
        for (int i = 0; i < 4 && (endPos + i) < newHeader.length; i++) {
            newHeader[endPos + i] = 0;
        }
        
        this.header = newHeader;
        this.headerSize = newHeader.length;
    }
}