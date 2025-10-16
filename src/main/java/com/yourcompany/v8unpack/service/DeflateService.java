package com.yourcompany.v8unpack.service;

import java.io.IOException;

/**
 * Сервис для упаковки (дефляции) данных с применением сжатия
 * 
 * Этот сервис отвечает за упаковку данных с применением сжатия для файлов 1С.
 */
public class DeflateService {
    
    private CompressionService compressionService;
    
    /**
     * Конструктор по умолчанию
     */
    public DeflateService() {
        this.compressionService = new CompressionService();
    }
    
    /**
     * Упаковать (дефлатировать) данные с применением сжатия
     * @param data данные для сжатия
     * @return сжатые данные
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public byte[] deflate(byte[] data) throws IOException {
        return compressionService.compress(data);
    }
    
    /**
     * Упаковать (дефлатировать) данные с применением сжатия с указанием уровня сжатия
     * @param data данные для сжатия
     * @param compressionLevel уровень сжатия (0-9)
     * @return сжатые данные
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public byte[] deflate(byte[] data, int compressionLevel) throws IOException {
        return compressionService.compress(data, compressionLevel);
    }
    
    /**
     * Сжать данные из файла в файл
     * @param inputFilePath путь к файлу с данными для сжатия
     * @param outputFilePath путь к файлу для записи сжатых данных
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public void deflateFile(String inputFilePath, String outputFilePath) throws IOException {
        // Читаем данные из файла
        byte[] data = com.yourcompany.v8unpack.util.FileUtils.readFileToByteArray(inputFilePath);
        
        // Сжимаем данные
        byte[] compressedData = deflate(data);
        
        // Записываем сжатые данные в файл
        com.yourcompany.v8unpack.util.FileUtils.writeByteArrayToFile(outputFilePath, compressedData);
    }
    
    /**
     * Сжать данные из файла в файл с указанием уровня сжатия
     * @param inputFilePath путь к файлу с данными для сжатия
     * @param outputFilePath путь к файлу для записи сжатых данных
     * @param compressionLevel уровень сжатия (0-9)
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public void deflateFile(String inputFilePath, String outputFilePath, int compressionLevel) throws IOException {
        // Читаем данные из файла
        byte[] data = com.yourcompany.v8unpack.util.FileUtils.readFileToByteArray(inputFilePath);
        
        // Сжимаем данные
        byte[] compressedData = deflate(data, compressionLevel);
        
        // Записываем сжатые данные в файл
        com.yourcompany.v8unpack.util.FileUtils.writeByteArrayToFile(outputFilePath, compressedData);
    }
}