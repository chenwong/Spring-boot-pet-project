package com.example.demo.service;

import com.example.demo.model.AdoptionApplication;
import org.springframework.context.ApplicationEvent;

/**
 * 领养申请提交事件
 */
public class AdoptionAppliedEvent extends ApplicationEvent {

    private final AdoptionApplication application;

    public AdoptionAppliedEvent(Object source, AdoptionApplication application) {
        super(source);
        this.application = application;
    }

    public AdoptionApplication getApplication() {
        return application;
    }
}
