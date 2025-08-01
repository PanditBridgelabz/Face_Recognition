package com.example;

import org.bytedeco.opencv.global.opencv_core;

import javax.swing.*;
import java.io.File;

public class Main {
    public static void main(String[] args) {
        System.out.println("OpenCV Version: " + opencv_core.CV_VERSION);
        SwingUtilities.invokeLater(() -> {
            File img1 = chooseImageFile("Select First Image");
            File img2 = chooseImageFile("Select Second Image");

            if (img1 != null && img2 != null) {
                boolean match = FaceComparator.compareFaces(img1.getAbsolutePath(), img2.getAbsolutePath());
                JOptionPane.showMessageDialog(null,
                        match ? "Faces Match ✅" : "Faces DON'T Match ❌");
            } else {
                JOptionPane.showMessageDialog(null, "Image selection cancelled.");
            }
        });
    }

    private static File chooseImageFile(String title) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(title);
        int result = fileChooser.showOpenDialog(null);
        return result == JFileChooser.APPROVE_OPTION ? fileChooser.getSelectedFile() : null;
    }
}
