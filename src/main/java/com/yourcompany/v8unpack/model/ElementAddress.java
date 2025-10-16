package com.yourcompany.v8unpack.model;

/**
 * Представление адреса элемента файла 1С:Предприятия
 * 
 * Этот класс содержит информацию о адресе элемента в файле 1С, включая
 * смещение в файле и размер данных.
 */
public class ElementAddress {
    // Адрес заголовка элемента
    private int elemHeaderAddr;
    
    // Адрес данных элемента
    private int elemDataAddr;
    
    // Сигнатура 0x7fffffff
    private int ffSignature;
    
    /**
     * Конструктор по умолчанию
     */
    public ElementAddress() {
        this.elemHeaderAddr = 0;
        this.elemDataAddr = 0;
        this.ffSignature = FileHeader.FF_SIGNATURE;
    }
    
    /**
     * Конструктор с параметрами
     * @param elemHeaderAddr адрес заголовка элемента
     * @param elemDataAddr адрес данных элемента
     * @param ffSignature сигнатура (всегда 0x7fffffff)
     */
    public ElementAddress(int elemHeaderAddr, int elemDataAddr, int ffSignature) {
        this.elemHeaderAddr = elemHeaderAddr;
        this.elemDataAddr = elemDataAddr;
        this.ffSignature = ffSignature;
    }
    
    /**
     * Получить адрес заголовка элемента
     * @return адрес заголовка элемента
     */
    public int getElemHeaderAddr() {
        return elemHeaderAddr;
    }
    
    /**
     * Установить адрес заголовка элемента
     * @param elemHeaderAddr адрес заголовка элемента
     */
    public void setElemHeaderAddr(int elemHeaderAddr) {
        this.elemHeaderAddr = elemHeaderAddr;
    }
    
    /**
     * Получить адрес данных элемента
     * @return адрес данных элемента
     */
    public int getElemDataAddr() {
        return elemDataAddr;
    }
    
    /**
     * Установить адрес данных элемента
     * @param elemDataAddr адрес данных элемента
     */
    public void setElemDataAddr(int elemDataAddr) {
        this.elemDataAddr = elemDataAddr;
    }
    
    /**
     * Получить сигнатуру
     * @return сигнатура (всегда 0x7fffffff)
     */
    public int getFfSignature() {
        return ffSignature;
    }
    
    /**
     * Установить сигнатуру
     * @param ffSignature сигнатура (всегда 0x7fffffff)
     */
    public void setFfSignature(int ffSignature) {
        this.ffSignature = ffSignature;
    }
    
    /**
     * Получить размер структуры адреса элемента
     * @return размер структуры адреса элемента в байтах
     */
    public static int getSize() {
        return 4 + 4 + 4; // 12 байт
    }
}