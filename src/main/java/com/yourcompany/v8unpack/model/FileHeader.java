package com.yourcompany.v8unpack.model;

/**
 * Представление заголовка файла 1С:Предприятия
 * 
 * Этот класс содержит информацию о заголовке файла 1С, включая версию формата,
 * количество элементов и другую метаинформацию.
 */
public class FileHeader {
    // Размер страницы по умолчанию
    public static final int DEFAULT_PAGE_SIZE = 512;
    
    // Сигнатура 0x7fffffff
    public static final int FF_SIGNATURE = 0x7fffffff;
    
    // Следующий адрес страницы
    private int nextPageAddr;
    
    // Размер страницы
    private int pageSize;
    
    // Версия хранилища
    private int storageVersion;
    
    // Зарезервировано (всегда 0x00000000)
    private int reserved;
    
    /**
     * Конструктор по умолчанию
     */
    public FileHeader() {
        this.nextPageAddr = FF_SIGNATURE;
        this.pageSize = DEFAULT_PAGE_SIZE;
        this.storageVersion = 0;
        this.reserved = 0;
    }
    
    /**
     * Конструктор с параметрами
     * @param nextPageAddr следующий адрес страницы
     * @param pageSize размер страницы
     * @param storageVersion версия хранилища
     * @param reserved зарезервированное значение
     */
    public FileHeader(int nextPageAddr, int pageSize, int storageVersion, int reserved) {
        this.nextPageAddr = nextPageAddr;
        this.pageSize = pageSize;
        this.storageVersion = storageVersion;
        this.reserved = reserved;
    }
    
    /**
     * Получить следующий адрес страницы
     * @return следующий адрес страницы
     */
    public int getNextPageAddr() {
        return nextPageAddr;
    }
    
    /**
     * Установить следующий адрес страницы
     * @param nextPageAddr следующий адрес страницы
     */
    public void setNextPageAddr(int nextPageAddr) {
        this.nextPageAddr = nextPageAddr;
    }
    
    /**
     * Получить размер страницы
     * @return размер страницы
     */
    public int getPageSize() {
        return pageSize;
    }
    
    /**
     * Установить размер страницы
     * @param pageSize размер страницы
     */
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
    
    /**
     * Получить версию хранилища
     * @return версия хранилища
     */
    public int getStorageVersion() {
        return storageVersion;
    }
    
    /**
     * Установить версию хранилища
     * @param storageVersion версия хранилища
     */
    public void setStorageVersion(int storageVersion) {
        this.storageVersion = storageVersion;
    }
    
    /**
     * Получить зарезервированное значение
     * @return зарезервированное значение
     */
    public int getReserved() {
        return reserved;
    }
    
    /**
     * Установить зарезервированное значение
     * @param reserved зарезервированное значение
     */
    public void setReserved(int reserved) {
        this.reserved = reserved;
    }
    
    /**
     * Получить размер заголовка файла
     * @return размер заголовка файла в байтах
     */
    public static int getSize() {
        return 4 + 4 + 4 + 4; // 16 байт
    }
}