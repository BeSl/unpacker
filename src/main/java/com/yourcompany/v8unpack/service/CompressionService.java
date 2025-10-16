package com.yourcompany.v8unpack.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * Сервис для работы со сжатием данных в файлах 1С:Предприятия
 * 
 * Этот сервис объединяет функции сжатия и распаковки данных.
 */
public class CompressionService {
    
    /**
     * Сжать данные с использованием алгоритма Deflate
     * @param data данные для сжатия
     * @return сжатые данные
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public byte[] compress(byte[] data) throws IOException {
        if (data == null) {
            return new byte[0];
        }
        
        // Создаем сжиматель
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        deflater.setInput(data);
        deflater.finish();
        
        // Буфер для сжатых данных
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream(data.length);
        
        byte[] buffer = new byte[1024];
        while (!deflater.finished()) {
            int count = deflater.deflate(buffer);
            outputStream.write(buffer, 0, count);
        }
        
        // Закрываем ресурсы
        deflater.end();
        outputStream.close();
        
        return outputStream.toByteArray();
    }
    
    /**
     * Распаковать данные с использованием алгоритма Inflate
     * @param compressedData сжатые данные
     * @return распакованные данные
     * @throws IOException если произошла ошибка ввода-вывода
     * @throws DataFormatException если данные имеют неверный формат
     */
    public byte[] decompress(byte[] compressedData) throws IOException, DataFormatException {
        if (compressedData == null || compressedData.length == 0) {
            return new byte[0];
        }
        
        // Создаем распаковщик (nowrap=true для raw DEFLATE, как в 1C)
        Inflater inflater = new Inflater(true);
        inflater.setInput(compressedData);
        
        // Буфер для распакованных данных
        int initialSize = Math.max(1024, Math.min(1 << 20, compressedData.length * 2));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream(initialSize);
        
        byte[] buffer = new byte[8192];
        int noProgressIters = 0;
        while (!inflater.finished()) {
            int count = inflater.inflate(buffer);
            if (count > 0) {
                outputStream.write(buffer, 0, count);
                noProgressIters = 0;
                continue;
            }
            // Нет прогресса
            if (inflater.needsDictionary()) {
                inflater.end();
                outputStream.close();
                throw new DataFormatException("Inflater requires a preset dictionary");
            }
            if (inflater.needsInput()) {
                // Вход исчерпан, но finished=false => данные обрезаны/повреждены
                inflater.end();
                outputStream.close();
                throw new DataFormatException("Truncated or invalid deflate stream (needs input before finished)");
            }
            if (++noProgressIters > 5) {
                inflater.end();
                outputStream.close();
                throw new DataFormatException("Inflater made no progress");
            }
        }
        
        // Закрываем ресурсы
        inflater.end();
        outputStream.close();
        
        return outputStream.toByteArray();
    }
    
    /**
     * Распаковать данные с указанием размера выходных данных
     * @param compressedData сжатые данные
     * @param uncompressedSize размер выходных данных
     * @return распакованные данные
     * @throws IOException если произошла ошибка ввода-вывода
     * @throws DataFormatException если данные имеют неверный формат
     */
    public byte[] decompress(byte[] compressedData, int uncompressedSize) throws IOException, DataFormatException {
        if (compressedData == null || compressedData.length == 0) {
            return new byte[0];
        }
        
        // Создаем распаковщик (nowrap=true для raw DEFLATE, как в 1C)
        Inflater inflater = new Inflater(true);
        inflater.setInput(compressedData);
        
        // Буфер для распакованных данных
        int initialSize = uncompressedSize > 0 ? uncompressedSize : Math.max(1024, Math.min(1 << 20, compressedData.length * 2));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream(initialSize);
        
        byte[] buffer = new byte[8192];
        int noProgressIters = 0;
        while (!inflater.finished()) {
            int count = inflater.inflate(buffer);
            if (count > 0) {
                outputStream.write(buffer, 0, count);
                noProgressIters = 0;
                continue;
            }
            if (inflater.needsDictionary()) {
                inflater.end();
                outputStream.close();
                throw new DataFormatException("Inflater requires a preset dictionary");
            }
            if (inflater.needsInput()) {
                inflater.end();
                outputStream.close();
                throw new DataFormatException("Truncated or invalid deflate stream (needs input before finished)");
            }
            if (++noProgressIters > 5) {
                inflater.end();
                outputStream.close();
                throw new DataFormatException("Inflater made no progress");
            }
        }
        
        // Закрываем ресурсы
        inflater.end();
        outputStream.close();
        
        return outputStream.toByteArray();
    }
    
    /**
     * Сжать данные с использованием алгоритма Deflate с указанием уровня сжатия
     * @param data данные для сжатия
     * @param compressionLevel уровень сжатия (0-9)
     * @return сжатые данные
     * @throws IOException если произошла ошибка ввода-вывода
     */
    public byte[] compress(byte[] data, int compressionLevel) throws IOException {
        if (data == null) {
            return new byte[0];
        }
        
        // Проверяем уровень сжатия
        if (compressionLevel < 0 || compressionLevel > 9) {
            compressionLevel = Deflater.BEST_COMPRESSION;
        }
        
        // Создаем сжиматель
        Deflater deflater = new Deflater(compressionLevel);
        deflater.setInput(data);
        deflater.finish();
        
        // Буфер для сжатых данных
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream(data.length);
        
        byte[] buffer = new byte[1024];
        while (!deflater.finished()) {
            int count = deflater.deflate(buffer);
            outputStream.write(buffer, 0, count);
        }
        
        // Закрываем ресурсы
        deflater.end();
        outputStream.close();
        
        return outputStream.toByteArray();
    }
}