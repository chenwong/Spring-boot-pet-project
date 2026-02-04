package com.example.demo.service;

import com.example.demo.model.AdoptionApplication;
import org.springframework.context.ApplicationEvent;

/**
 * 领养申请审核事件
 */
public class AdoptionReviewedEvent extends ApplicationEvent {

    private final AdoptionApplication application;

    public AdoptionReviewedEvent(Object source, AdoptionApplication application) {
        super(source);
        this.application = application;
    }

    public AdoptionApplication getApplication() {
        return application;
    }
}
