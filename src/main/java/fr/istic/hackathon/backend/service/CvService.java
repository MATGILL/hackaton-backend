package fr.istic.hackathon.backend.service;

import java.io.InputStream;

public interface CvService {

    void uploadCV(String objectName, InputStream inputStream, String contentType);

    InputStream downloadCV(String objectName);
}
