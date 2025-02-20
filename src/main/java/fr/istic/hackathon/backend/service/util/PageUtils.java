package fr.istic.hackathon.backend.service.util;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

public class PageUtils {

    public static <T> Page<T> mergePages(Page<T> page1, Page<T> page2) {
        List<T> mergedContent = new ArrayList<>();
        mergedContent.addAll(page1.getContent());
        mergedContent.addAll(page2.getContent());

        Pageable pageable = page1.getPageable();

        long totalElements = page1.getTotalElements() + page2.getTotalElements();

        return new PageImpl<>(mergedContent, pageable, totalElements);
    }
}
