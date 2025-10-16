package com.yourcompany.v8unpack.util;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Утилиты для работы с памятью
 * 
 * Этот класс содержит вспомогательные методы для работы с памятью,
 * такие как преобразование между различными типами данных и байтовыми массивами.
 */
public class MemoryUtils {
    
    /**
     * Преобразовать int в массив байтов (little-endian)
     * @param value значение для преобразования
     * @return массив байтов
     */
    public static byte[] intToByteArray(int value) {
        return ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array();
    }
    
    /**
     * Преобразовать массив байтов в int (little-endian)
     * @param bytes массив байтов для преобразования
     * @return значение int
     */
    public static int byteArrayToInt(byte[] bytes) {
        if (bytes == null || bytes.length < 4) {
            return 0;
        }
        return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getInt();
    }
    
    /**
     * Преобразовать массив байтов в int (little-endian) с указанным смещением
     * @param bytes массив байтов для преобразования
     * @param offset смещение в массиве байтов
     * @return значение int
     */
    public static int byteArrayToInt(byte[] bytes, int offset) {
        if (bytes == null || bytes.length < offset + 4) {
            return 0;
        }
        return ByteBuffer.wrap(bytes, offset, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
    }
    
    /**
     * Преобразовать long в массив байтов (little-endian)
     * @param value значение для преобразования
     * @return массив байтов
     */
    public static byte[] longToByteArray(long value) {
        return ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(value).array();
    }
    
    /**
     * Преобразовать массив байтов в long (little-endian)
     * @param bytes массив байтов для преобразования
     * @return значение long
     */
    public static long byteArrayToLong(byte[] bytes) {
        if (bytes == null || bytes.length < 8) {
            return 0;
        }
        return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getLong();
    }
    
    /**
     * Преобразовать массив байтов в long (little-endian) с указанным смещением
     * @param bytes массив байтов для преобразования
     * @param offset смещение в массиве байтов
     * @return значение long
     */
    public static long byteArrayToLong(byte[] bytes, int offset) {
        if (bytes == null || bytes.length < offset + 8) {
            return 0;
        }
        return ByteBuffer.wrap(bytes, offset, 8).order(ByteOrder.LITTLE_ENDIAN).getLong();
    }
    
    /**
     * Преобразовать шестнадцатеричную строку в int
     * @param hex шестнадцатеричная строка
     * @return значение int
     */
    public static int hexToInt(String hex) {
        if (hex == null || hex.isEmpty()) {
            return 0;
        }
        
        // Удаляем пробелы в начале и конце
        hex = hex.trim();
        
        // Находим конец значащей части строки
        int end = 0;
        for (int i = 0; i < hex.length(); i++) {
            char c = Character.toLowerCase(hex.charAt(i));
            if ((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f')) {
                end = i + 1;
            } else if (c == ' ') {
                break;
            } else {
                break;
            }
        }
        
        if (end == 0) {
            return 0;
        }
        
        try {
            return Integer.parseInt(hex.substring(0, end), 16);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    /**
     * Преобразовать int в шестнадцатеричную строку
     * @param value значение для преобразования
     * @return шестнадцатеричная строка
     */
    public static String intToHex(int value) {
        return String.format("%08x", value);
    }
    
    /**
     * Объединить два массива байтов
     * @param array1 первый массив байтов
     * @param array2 второй массив байтов
     * @return объединенный массив байтов
     */
    public static byte[] concatArrays(byte[] array1, byte[] array2) {
        if (array1 == null) {
            return array2 != null ? array2.clone() : new byte[0];
        }
        if (array2 == null) {
            return array1.clone();
        }
        
        byte[] result = new byte[array1.length + array2.length];
        System.arraycopy(array1, 0, result, 0, array1.length);
        System.arraycopy(array2, 0, result, array1.length, array2.length);
        return result;
    }
}