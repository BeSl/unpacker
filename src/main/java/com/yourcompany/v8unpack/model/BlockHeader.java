package com.yourcompany.v8unpack.model;

/**
 * Представление заголовка блока данных файла 1С:Предприятия
 * 
 * Этот класс содержит информацию о заголовке блока данных в файле 1С,
 * включая информацию о сжатии и размере данных.
 */
public class BlockHeader {
    // Символы окончания строки
    public static final char EOL_0D = 0x0d;
    public static final char EOL_0A = 0x0a;
    public static final char EOL2_0D = 0x0d;
    public static final char EOL2_0A = 0x0a;
    
    // Пробелы
    public static final char SPACE = 0x20;
    
    // Символ окончания строки 0x0D
    private char eol0D;
    
    // Символ окончания строки 0x0A
    private char eol0A;
    
    // Размер данных в шестнадцатеричном формате (8 байт)
    private String dataSizeHex;
    
    // Пробел
    private char space1;
    
    // Размер страницы в шестнадцатеричном формате (8 байт)
    private String pageSizeHex;
    
    // Пробел
    private char space2;
    
    // Адрес следующей страницы в шестнадцатеричном формате (8 байт)
    private String nextPageAddrHex;
    
    // Пробел
    private char space3;
    
    // Символ окончания строки 2 0x0D
    private char eol20D;
    
    // Символ окончания строки 2 0x0A
    private char eol20A;
    
    /**
     * Конструктор по умолчанию
     */
    public BlockHeader() {
        this.eol0D = EOL_0D;
        this.eol0A = EOL_0A;
        this.dataSizeHex = "00000000";
        this.space1 = SPACE;
        this.pageSizeHex = "00000200"; // 512 в шестнадцатеричном
        this.space2 = SPACE;
        this.nextPageAddrHex = "7fffffff";
        this.space3 = SPACE;
        this.eol20D = EOL2_0D;
        this.eol20A = EOL2_0A;
    }
    
    /**
     * Конструктор с параметрами
     * @param dataSize размер данных
     * @param pageSize размер страницы
     * @param nextPageAddr адрес следующей страницы
     */
    public BlockHeader(int dataSize, int pageSize, int nextPageAddr) {
        this.eol0D = EOL_0D;
        this.eol0A = EOL_0A;
        this.dataSizeHex = String.format("%08x", dataSize);
        this.space1 = SPACE;
        this.pageSizeHex = String.format("%08x", pageSize);
        this.space2 = SPACE;
        this.nextPageAddrHex = String.format("%08x", nextPageAddr);
        this.space3 = SPACE;
        this.eol20D = EOL2_0D;
        this.eol20A = EOL2_0A;
    }
    
    /**
     * Проверить корректность заголовка блока
     * @return true, если заголовок блока корректен, иначе false
     */
    public boolean isValid() {
        return eol0D == EOL_0D && 
               eol0A == EOL_0A && 
               space1 == SPACE && 
               space2 == SPACE && 
               space3 == SPACE && 
               eol20D == EOL2_0D && 
               eol20A == EOL2_0A;
    }
    
    /**
     * Получить размер данных
     * @return размер данных
     */
    public int getDataSize() {
        try {
            return Integer.parseInt(dataSizeHex, 16);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    /**
     * Установить размер данных
     * @param dataSize размер данных
     */
    public void setDataSize(int dataSize) {
        this.dataSizeHex = String.format("%08x", dataSize);
    }
    
    /**
     * Получить размер страницы
     * @return размер страницы
     */
    public int getPageSize() {
        try {
            return Integer.parseInt(pageSizeHex, 16);
        } catch (NumberFormatException e) {
            return FileHeader.DEFAULT_PAGE_SIZE;
        }
    }
    
    /**
     * Установить размер страницы
     * @param pageSize размер страницы
     */
    public void setPageSize(int pageSize) {
        this.pageSizeHex = String.format("%08x", pageSize);
    }
    
    /**
     * Получить адрес следующей страницы
     * @return адрес следующей страницы
     */
    public int getNextPageAddr() {
        try {
            return Integer.parseInt(nextPageAddrHex, 16);
        } catch (NumberFormatException e) {
            return FileHeader.FF_SIGNATURE;
        }
    }
    
    /**
     * Установить адрес следующей страницы
     * @param nextPageAddr адрес следующей страницы
     */
    public void setNextPageAddr(int nextPageAddr) {
        this.nextPageAddrHex = String.format("%08x", nextPageAddr);
    }
    
    /**
     * Получить символ окончания строки 0x0D
     * @return символ окончания строки 0x0D
     */
    public char getEol0D() {
        return eol0D;
    }
    
    /**
     * Установить символ окончания строки 0x0D
     * @param eol0D символ окончания строки 0x0D
     */
    public void setEol0D(char eol0D) {
        this.eol0D = eol0D;
    }
    
    /**
     * Получить символ окончания строки 0x0A
     * @return символ окончания строки 0x0A
     */
    public char getEol0A() {
        return eol0A;
    }
    
    /**
     * Установить символ окончания строки 0x0A
     * @param eol0A символ окончания строки 0x0A
     */
    public void setEol0A(char eol0A) {
        this.eol0A = eol0A;
    }
    
    /**
     * Получить размер данных в шестнадцатеричном формате
     * @return размер данных в шестнадцатеричном формате
     */
    public String getDataSizeHex() {
        return dataSizeHex;
    }
    
    /**
     * Установить размер данных в шестнадцатеричном формате
     * @param dataSizeHex размер данных в шестнадцатеричном формате
     */
    public void setDataSizeHex(String dataSizeHex) {
        this.dataSizeHex = dataSizeHex;
    }
    
    /**
     * Получить пробел 1
     * @return пробел 1
     */
    public char getSpace1() {
        return space1;
    }
    
    /**
     * Установить пробел 1
     * @param space1 пробел 1
     */
    public void setSpace1(char space1) {
        this.space1 = space1;
    }
    
    /**
     * Получить размер страницы в шестнадцатеричном формате
     * @return размер страницы в шестнадцатеричном формате
     */
    public String getPageSizeHex() {
        return pageSizeHex;
    }
    
    /**
     * Установить размер страницы в шестнадцатеричном формате
     * @param pageSizeHex размер страницы в шестнадцатеричном формате
     */
    public void setPageSizeHex(String pageSizeHex) {
        this.pageSizeHex = pageSizeHex;
    }
    
    /**
     * Получить пробел 2
     * @return пробел 2
     */
    public char getSpace2() {
        return space2;
    }
    
    /**
     * Установить пробел 2
     * @param space2 пробел 2
     */
    public void setSpace2(char space2) {
        this.space2 = space2;
    }
    
    /**
     * Получить адрес следующей страницы в шестнадцатеричном формате
     * @return адрес следующей страницы в шестнадцатеричном формате
     */
    public String getNextPageAddrHex() {
        return nextPageAddrHex;
    }
    
    /**
     * Установить адрес следующей страницы в шестнадцатеричном формате
     * @param nextPageAddrHex адрес следующей страницы в шестнадцатеричном формате
     */
    public void setNextPageAddrHex(String nextPageAddrHex) {
        this.nextPageAddrHex = nextPageAddrHex;
    }
    
    /**
     * Получить пробел 3
     * @return пробел 3
     */
    public char getSpace3() {
        return space3;
    }
    
    /**
     * Установить пробел 3
     * @param space3 пробел 3
     */
    public void setSpace3(char space3) {
        this.space3 = space3;
    }
    
    /**
     * Получить символ окончания строки 2 0x0D
     * @return символ окончания строки 2 0x0D
     */
    public char getEol20D() {
        return eol20D;
    }
    
    /**
     * Установить символ окончания строки 2 0x0D
     * @param eol20D символ окончания строки 2 0x0D
     */
    public void setEol20D(char eol20D) {
        this.eol20D = eol20D;
    }
    
    /**
     * Получить символ окончания строки 2 0x0A
     * @return символ окончания строки 2 0x0A
     */
    public char getEol20A() {
        return eol20A;
    }
    
    /**
     * Установить символ окончания строки 2 0x0A
     * @param eol20A символ окончания строки 2 0x0A
     */
    public void setEol20A(char eol20A) {
        this.eol20A = eol20A;
    }
    
    /**
     * Получить размер заголовка блока
     * @return размер заголовка блока в байтах
     */
    public static int getSize() {
        return 1 + 1 + 8 + 1 + 8 + 1 + 8 + 1 + 1 + 1; // 30 байт
    }
}