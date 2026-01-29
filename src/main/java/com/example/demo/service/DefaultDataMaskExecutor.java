package com.example.demo.service;

import com.example.demo.model.dto.OrderDetailDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;

@Slf4j
@Component
public class DefaultDataMaskExecutor implements DataMaskExecutor {

    /* ==================== 策略表 ==================== */

    private final Map<OrderPermission.DataMaskType, Function<String, String>> strategies = new HashMap<>();

    public DefaultDataMaskExecutor() {
        // 注册内置策略
        strategies.put(OrderPermission.DataMaskType.PHONE,        this::maskPhone);
        strategies.put(OrderPermission.DataMaskType.EMAIL,        this::maskEmail);
        strategies.put(OrderPermission.DataMaskType.ADDRESS,      this::maskAddress);
        strategies.put(OrderPermission.DataMaskType.ID_CARD,      this::maskIdCard);
        strategies.put(OrderPermission.DataMaskType.BANK_CARD,    this::maskBankCard);
        strategies.put(OrderPermission.DataMaskType.FULL_NAME,    this::maskName);
        strategies.put(OrderPermission.DataMaskType.PRICE_DETAIL, this::maskPriceDetail);
    }

    /* -------------------- 单值脱敏 -------------------- */

    @Override
    public String mask(String value, OrderPermission.DataMaskType type) {
        if (value == null || value.isBlank()) return value;
        Function<String, String> strategy = strategies.get(type);
        if (strategy == null) {
            log.warn("未注册脱敏策略: {}", type);
            return "****";
        }
        return strategy.apply(value);
    }

    /* -------------------- 对象级脱敏 -------------------- */

    @Override
    @SuppressWarnings("unchecked")
    public <T> T maskObject(T dto, Iterable<OrderPermission.DataMaskType> maskTypes) {
        if (dto == null) return null;

        for (OrderPermission.DataMaskType maskType : maskTypes) {
            switch (maskType) {
//                case PHONE     -> maskPhoneFields(dto);
//                case EMAIL     -> maskEmailFields(dto);
                case ADDRESS   -> maskAddressFields(dto);
//                case ID_CARD   -> maskIdCardFields(dto);
//                case BANK_CARD -> maskBankCardFields(dto);
                case FULL_NAME -> maskNameFields(dto);
//                case PRICE_DETAIL -> maskPriceFields(dto);
            }
        }
        return dto;
    }

    /* ==================== 具体策略 ==================== */

    private String maskPhone(String phone) {
        if (phone.length() != 11) return "****";
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    private String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) return "*@***";
        return email.charAt(0) + "****" + email.substring(at);
    }

    private String maskAddress(String address) {
        // 保留省市，其余用 *** 替代
        String[] arr = address.split("市|区|县", 3);
        if (arr.length >= 2) return arr[0] + "市***";
        return "***";
    }

    private String maskIdCard(String id) {
        if (id.length() != 18) return "******************";
        return id.substring(0, 6) + "********" + id.substring(14);
    }

    private String maskBankCard(String card) {
        String clean = card.replaceAll("\\s", "");
        if (clean.length() < 8) return "****";
        return clean.substring(0, 4) + " **** **** " + clean.substring(clean.length() - 4);
    }

    private String maskName(String name) {
        if (name.length() <= 1) return "*";
        return name.charAt(0) + repeat("*", name.length() - 1);
    }

    private String maskPriceDetail(String price) {
        // 示例：只保留整数部分
        try {
            int idx = price.indexOf('.');
            return idx > 0 ? price.substring(0, idx) + ".**" : price + ".**";
        } catch (Exception e) {
            return "**";
        }
    }

    /* ==================== 字段级映射 ==================== */

//    private void maskPhoneFields(Object dto) {
//        if (dto instanceof OrderDetailDTO d) {
//            if (d.getShippingAddress() != null)
//                d.getShippingAddress().setPhone(mask(d.getShippingAddress().getPhone(), OrderPermission.DataMaskType.PHONE));
//            if (d.getBillingAddress() != null)
//                d.getBillingAddress().setPhone(mask(d.getBillingAddress().getPhone(), OrderPermission.DataMaskType.PHONE));
//            if (d.getPayment() != null)
//                d.getPayment().setPayerPhone(mask(d.getPayment().getPayerPhone(), OrderPermission.DataMaskType.PHONE));
//        }
//    }

//    private void maskEmailFields(Object dto) {
//        if (dto instanceof OrderDetailDTO d && d.getUserEmail() != null) {
//            d.setUserEmail(mask(d.getUserEmail(), DataMaskType.EMAIL));
//        }
//    }

    private void maskAddressFields(Object dto) {
        if (dto instanceof OrderDetailDTO d && d.getShippingAddress() != null) {
            String raw = d.getShippingAddress().getFullAddress();
            d.getShippingAddress().setFullAddress(mask(raw, OrderPermission.DataMaskType.ADDRESS));
        }
    }

//    private void maskIdCardFields(Object dto) {
//        if (dto instanceof OrderDetailDTO d && d.getPayment() != null) {
//            d.getPayment().setPayerIdCard(mask(d.getPayment().getPayerIdCard(), OrderPermission.DataMaskType.ID_CARD));
//        }
//    }
//
//    private void maskBankCardFields(Object dto) {
//        if (dto instanceof OrderDetailDTO d && d.getPayment() != null) {
//            d.getPayment().setCardNo(mask(d.getPayment().getCardNo(), DataMaskType.BANK_CARD));
//        }
//    }

    private void maskNameFields(Object dto) {
        if (dto instanceof OrderDetailDTO d) {
            if (d.getShippingAddress() != null)
                d.getShippingAddress().setContactName(mask(d.getShippingAddress().getContactName(), OrderPermission.DataMaskType.FULL_NAME));
            if (d.getBillingAddress() != null)
                d.getBillingAddress().setContactName(mask(d.getBillingAddress().getContactName(), OrderPermission.DataMaskType.FULL_NAME));
        }
    }

//    private void maskPriceFields(Object dto) {
//        if (dto instanceof OrderDetailDTO d) {
//            d.setPriceDetail(mask(d.getPriceDetail(), DataMaskType.PRICE_DETAIL));
//        }
//    }

    /* ==================== 工具 ==================== */

    private String repeat(String s, int count) {
        return String.valueOf(s).repeat(Math.max(0, count));
    }
}
