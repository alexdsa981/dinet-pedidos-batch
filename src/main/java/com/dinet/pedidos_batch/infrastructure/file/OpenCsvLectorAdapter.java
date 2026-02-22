package com.dinet.pedidos_batch.infrastructure.file;

import com.dinet.pedidos_batch.application.port.out.LectorArchivoOutPort;
import com.opencsv.CSVReader;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class OpenCsvLectorAdapter implements LectorArchivoOutPort {

    @Override
    public List<String[]> extraerLineas(byte[] archivoBytes) {
        List<String[]> filas = new ArrayList<>();

        try (BufferedReader fileReader = new BufferedReader(
                new InputStreamReader(new ByteArrayInputStream(archivoBytes), StandardCharsets.UTF_8));
             CSVReader csvReader = new CSVReader(fileReader)) {

            csvReader.readNext();

            String[] linea;
            while ((linea = csvReader.readNext()) != null) {
                filas.add(linea);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error al leer el archivo con OpenCSV", e);
        }

        return filas;
    }
}