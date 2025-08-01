package com.example;

import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_features2d.*;
import org.bytedeco.opencv.opencv_imgproc.*;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;
import org.bytedeco.opencv.global.opencv_imgcodecs;

import static org.bytedeco.opencv.global.opencv_core.*;
import static org.bytedeco.opencv.global.opencv_features2d.*;

public class FaceComparator {

    static final CascadeClassifier faceDetector = new CascadeClassifier("src/main/resources/haarcascade_frontalface_default.xml");

    public static boolean compareFaces(String imgPath1, String imgPath2) {
        Mat img1 = opencv_imgcodecs.imread(imgPath1, opencv_imgcodecs.IMREAD_GRAYSCALE);
        Mat img2 = opencv_imgcodecs.imread(imgPath2, opencv_imgcodecs.IMREAD_GRAYSCALE);

        if (img1.empty() || img2.empty()) {
            System.out.println("Could not read one of the images.");
            return false;
        }

        img1 = detectAndCropFace(img1);
        img2 = detectAndCropFace(img2);

        if (img1 == null || img2 == null) {
            System.out.println("Could not detect faces in one of the images.");
            return false;
        }

        ORB orb = ORB.create();
        KeyPointVector keypoints1 = new KeyPointVector();
        KeyPointVector keypoints2 = new KeyPointVector();
        Mat descriptors1 = new Mat();
        Mat descriptors2 = new Mat();

        orb.detectAndCompute(img1, new Mat(), keypoints1, descriptors1);
        orb.detectAndCompute(img2, new Mat(), keypoints2, descriptors2);

        // 🛡️ Add this guard to avoid crashing
        if (descriptors1.empty() || descriptors2.empty()) {
            System.out.println("One of the descriptor sets is empty.");
            return false;
        }

        // 🧠 Ensure both descriptors have same type and dimensions
        if (descriptors1.type() != descriptors2.type() || descriptors1.cols() != descriptors2.cols()) {
            System.out.println("Descriptor types or dimensions don't match.");
            return false;
        }

        BFMatcher matcher = new BFMatcher(NORM_HAMMING, false);
        DMatchVectorVector knnMatches = new DMatchVectorVector();
        matcher.knnMatch(descriptors1, descriptors2, knnMatches, 2);

        int goodMatches = 0;
        for (long i = 0; i < knnMatches.size(); i++) {
            DMatchVector matches = knnMatches.get(i);
            if (matches.size() >= 2) {
                DMatch m1 = matches.get(0);
                DMatch m2 = matches.get(1);
                if (m1.distance() < 0.75 * m2.distance()) {
                    goodMatches++;
                }
            }
        }

        System.out.println("Good matches: " + goodMatches);
        return goodMatches > 20;  // Adjustable
    }

    private static Mat detectAndCropFace(Mat image) {
        RectVector faces = new RectVector();
        faceDetector.detectMultiScale(image, faces);
        if (faces.size() > 0) {
            Rect face = faces.get(0);
            return new Mat(image, face).clone();  // clone to avoid issues
        }
        return null;
    }
}
