package com.servicewhale.agenthubmiddleware.service;

import com.servicewhale.agenthubmiddleware.web.dto.Enterprise;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;

@Service
public class EnterpriseColorService {

    private final Map<Enterprise, String> colorMap = new EnumMap<>(Enterprise.class);

    public EnterpriseColorService() {
        colorMap.put(Enterprise.Delta, "#D62631");
        colorMap.put(Enterprise.BW, "#FFDA37");
        colorMap.put(Enterprise.Haier, "#086EC1");
        colorMap.put(Enterprise.Noritz, "#D62631");
        colorMap.put(Enterprise.IKO, "#D62631");
        colorMap.put(Enterprise.Essency, "#F35A2D");
        colorMap.put(Enterprise.GE, "#086EC1");
    }

    public String getColorForEnterprise(Enterprise enterprise) {
        return colorMap.get(enterprise);
    }

    public String getColorForChannelCode(String channelCode) {
        if (channelCode == null) {
            return null;
        }
        return switch (channelCode.toUpperCase()) {
            case "BW" -> colorMap.get(Enterprise.BW);
            case "DELTA" -> colorMap.get(Enterprise.Delta);
            case "ES" -> colorMap.get(Enterprise.Essency);
            case "GEA" -> colorMap.get(Enterprise.GE);
            case "HAIER" -> colorMap.get(Enterprise.Haier);
            case "IKO" -> colorMap.get(Enterprise.IKO);
            case "NZ" -> colorMap.get(Enterprise.Noritz);
            default -> null;
        };
    }
}
