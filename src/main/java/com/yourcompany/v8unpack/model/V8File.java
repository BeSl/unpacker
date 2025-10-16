package com.yourcompany.v8unpack.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Представление файла 1С:Предприятия (cf, epf, erf и др.)
 * 
 * Этот класс содержит информацию о структуре файла 1С, включая заголовок файла,
 * элементы и блоки данных.
 */
public class V8File {
    // Заголовок файла
    private FileHeader fileHeader;
    
    // Адреса элементов
    private List<ElementAddress> elemsAddrs;
    
    // Элементы файла
    private List<V8Element> elems;
    
    // Упакованы ли данные
    private boolean isDataPacked;
    
    /**
     * Конструктор по умолчанию
     */
    public V8File() {
        this.fileHeader = new FileHeader();
        this.elemsAddrs = new ArrayList<>();
        this.elems = new ArrayList<>();
        this.isDataPacked = true;
    }
    
    /**
     * Конструктор копирования
     * @param src исходный объект V8File
     */
    public V8File(V8File src) {
        this.fileHeader = new FileHeader(
            src.fileHeader.getNextPageAddr(),
            src.fileHeader.getPageSize(),
            src.fileHeader.getStorageVersion(),
            src.fileHeader.getReserved()
        );
        
        this.elemsAddrs = new ArrayList<>();
        for (ElementAddress addr : src.elemsAddrs) {
            this.elemsAddrs.add(new ElementAddress(
                addr.getElemHeaderAddr(),
                addr.getElemDataAddr(),
                addr.getFfSignature()
            ));
        }
        
        this.elems = new ArrayList<>();
        for (V8Element elem : src.elems) {
            // Глубокое копирование элемента
            V8Element newElem = new V8Element();
            newElem.setHeader(elem.getHeader());
            newElem.setData(elem.getData());
            newElem.setV8File(elem.isV8File());
            newElem.setNeedUnpack(elem.isNeedUnpack());
            // Копируем распакованные данные
            newElem.setUnpackedData(new V8File(elem.getUnpackedData()));
            this.elems.add(newElem);
        }
        
        this.isDataPacked = src.isDataPacked;
    }
    
    /**
     * Получить заголовок файла
     * @return заголовок файла
     */
    public FileHeader getHeader() {
        return fileHeader;
    }
    
    /**
     * Установить заголовок файла
     * @param fileHeader заголовок файла
     */
    public void setHeader(FileHeader fileHeader) {
        this.fileHeader = fileHeader;
    }
    
    /**
     * Получить адреса элементов
     * @return список адресов элементов
     */
    public List<ElementAddress> getElemsAddrs() {
        return elemsAddrs;
    }
    
    /**
     * Установить адреса элементов
     * @param elemsAddrs список адресов элементов
     */
    public void setElemsAddrs(List<ElementAddress> elemsAddrs) {
        this.elemsAddrs = elemsAddrs != null ? elemsAddrs : new ArrayList<>();
    }
    
    /**
     * Получить элементы файла
     * @return список элементов файла
     */
    public List<V8Element> getElements() {
        return elems;
    }
    
    /**
     * Установить элементы файла
     * @param elems список элементов файла
     */
    public void setElements(List<V8Element> elems) {
        this.elems = elems != null ? elems : new ArrayList<>();
    }
    
    /**
     * Добавить элемент в файл
     * @param element элемент для добавления
     */
    public void addElement(V8Element element) {
        if (element != null) {
            elems.add(element);
        }
    }
    
    /**
     * Удалить элемент из файла
     * @param element элемент для удаления
     * @return true, если элемент был удален, иначе false
     */
    public boolean removeElement(V8Element element) {
        return elems.remove(element);
    }
    
    /**
     * Получить количество элементов в файле
     * @return количество элементов в файле
     */
    public int getElementCount() {
        return elems != null ? elems.size() : 0;
    }
    
    /**
     * Проверить, упакованы ли данные
     * @return true, если данные упакованы, иначе false
     */
    public boolean isDataPacked() {
        return isDataPacked;
    }
    
    /**
     * Установить, упакованы ли данные
     * @param isDataPacked true, если данные упакованы, иначе false
     */
    public void setDataPacked(boolean isDataPacked) {
        this.isDataPacked = isDataPacked;
    }
    
    /**
     * Очистить элементы файла
     */
    public void clearElements() {
        elems.clear();
        elemsAddrs.clear();
    }
    
    /**
     * Проверить, является ли файл файлом 1С V8
     * @param fileData данные файла
     * @return true, если файл является файлом 1С V8, иначе false
     */
    public static boolean isV8File(byte[] fileData) {
        if (fileData == null || fileData.length < 32) {
            return false;
        }
        
        // В файлах 1С заголовок блока — это строка из трех 8-символьных HEX чисел,
        // разделенных пробелами, заканчивающаяся CRLF. Она может быть не в нуле.
        int scanLimit = Math.min(fileData.length, 2048);
        for (int i = 0; i + 27 < scanLimit; i++) {
            // Проверим шаблон: 8 hex, space, 8 hex, space, 7fffffff, optional space, CR/LF
            if (isHexBlockHeaderAt(fileData, i)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isHexBlockHeaderAt(byte[] data, int offset) {
        // Формат: hhhhhhhh[ ]hhhhhhhh[ ]7fffffff[ ][\r][\n]
        int pos = offset;
        if (!isHex8(data, pos)) return false; pos += 8;
        if (!isSpace(data, pos)) return false; pos += 1;
        if (!isHex8(data, pos)) return false; pos += 8;
        if (!isSpace(data, pos)) return false; pos += 1;
        // 7fffffff
        if (pos + 8 > data.length) return false;
        for (int k = 0; k < 8; k++) {
            byte c = data[pos + k];
            char ch = (char) c;
            char exp = "7fffffff".charAt(k);
            if (Character.toLowerCase(ch) != exp) return false;
        }
        pos += 8;
        // optional space
        if (pos < data.length && isSpace(data, pos)) pos += 1;
        // CR LF
        if (pos + 2 > data.length) return false;
        return data[pos] == BlockHeader.EOL_0D && data[pos + 1] == BlockHeader.EOL_0A;
    }

    private static boolean isHex8(byte[] data, int pos) {
        if (pos + 8 > data.length) return false;
        for (int i = 0; i < 8; i++) {
            byte c = data[pos + i];
            char ch = Character.toLowerCase((char) c);
            if (!((ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'f'))) return false;
        }
        return true;
    }

    private static boolean isSpace(byte[] data, int pos) {
        return pos < data.length && data[pos] == BlockHeader.SPACE;
    }
}