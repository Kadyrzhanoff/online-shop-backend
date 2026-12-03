package com.example.onlineshop.event;

import com.example.onlineshop.service.ImageStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class ImageDeletedEventListener {

    private final ImageStorageService imageStorageService;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleImageDeleted(ImageDeletedEvent event) {
        try {
            imageStorageService.delete(event.publicId());
        } catch (RuntimeException e) {
            log.error(
                    "Failed to delete image from storage: {}",
                    event.publicId(),
                    e
            );
        }
    }
}