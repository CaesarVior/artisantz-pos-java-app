package service;

import java.io.IOException;
import java.nio.file.Path;
import model.OcrValidationResult;

public interface OcrService {
    OcrValidationResult validateProof(Path imageFile, long nominal) throws IOException, InterruptedException;
}
