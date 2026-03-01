package com.simulator.util;

import com.simulator.model.Circuit;

import java.io.*;

public class CircuitFileManager {

    public static void save(Circuit circuit, File file) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(circuit);
        }
    }

    public static Circuit load(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (Circuit) ois.readObject();
        }
    }
    
    public static void exportTruthTableToCSV(String csvData, File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(csvData);
        }
    }
}
