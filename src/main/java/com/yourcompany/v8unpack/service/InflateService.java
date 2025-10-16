package com.yourcompany.v8unpack.service;

import java.io.IOException;
import java.util.zip.DataFormatException;

/**
 * Сервис для распаковки (инфляции) сжатых данных
 * 
 * Этот сервис отвечает за распаковку сжатых данных из файлов 1С.
 */
public class InflateService {
    
    private CompressionService compressionService;
    
    /**
     * Конструктор по умолчанию
     */
    public InflateService() {
        this.compressionService = new CompressionService();
    }
    
    /**
     * Распаковать (инфлатировать) сжатые данные
     * @param compressedData сжатые данные
     * @return распакованные данные
     * @throws IOException если произошла ошибка ввода-вывода
     * @throws DataFormatException если данные имеют неверный формат
     */
    public byte[] inflate(byte[] compressedData) throws IOException, DataFormatException {
        return compressionService.decompress(compressedData);
    }
    
    /**
     * Распаковать (инфлатировать) сжатые данные с указанием размера выходных данных
     * @param compressedData сжатые данные
     * @param uncompressedSize размер выходных данных
     * @return распакованные данные
     * @throws IOException если произошла ошибка ввода-вывода
     * @throws DataFormatException если данные имеют неверный формат
     */
    public byte[] inflate(byte[] compressedData, int uncompressedSize) throws IOException, DataFormatException {
        return compressionService.decompress(compressedData, uncompressedSize);
    }
    
    /**
     * Распаковать данные из файла в файл
     * @param inputFilePath путь к файлу со сжатыми данными
     * @param outputFilePath путь к файлу для записи распакованных данных
     * @throws IOException если произошла ошибка ввода-вывода
     * @throws DataFormatException если данные имеют неверный формат
     */
    public void inflateFile(String inputFilePath, String outputFilePath) throws IOException, DataFormatException {
        // Читаем сжатые данные из файла
        byte[] compressedData = com.yourcompany.v8unpack.util.FileUtils.readFileToByteArray(inputFilePath);
        
        // Распаковываем данные
        byte[] uncompressedData = inflate(compressedData);
        
        // Записываем распакованные данные в файл
        com.yourcompany.v8unpack.util.FileUtils.writeByteArrayToFile(outputFilePath, uncompressedData);
    }
}