package com.servicewhale.agenthubmiddleware.web;

import com.servicewhale.agenthubmiddleware.model.ContractorIdMap;
import com.servicewhale.agenthubmiddleware.service.IdMapService;
import com.servicewhale.agenthubmiddleware.web.dto.ContractorFullUpsertRequest;
import com.servicewhale.agenthubmiddleware.web.dto.ContractorStatusUpdateRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/idmap-test")
public class IdMapController {

    private final IdMapService service;

    public IdMapController(IdMapService service) {
        this.service = service;
    }

    // ----- simple test upsert (just ids) -----
    @PostMapping("/upsert")
    public ContractorIdMap upsertBasic(@RequestParam Long cwAccId,
                                       @RequestParam Long cSwId) {
        return service.upsertBasic(cwAccId, cSwId);
    }

    // Get SW contractor id (and metadata) from CW account id
    @GetMapping("/sw-id-from-cw-acc-id/{cwAccId}")
    public ResponseEntity<?> swForCw(@PathVariable("cwAccId") Long cwAccId) {
        return service.findByCwAccId(cwAccId)
                .map(row -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("contractor_sw_id", row.getContractorSwId());
                    body.put("contractor_name", row.getBusinessName());
                    body.put("contractor_email", row.getContractorEmail());
                    body.put("cw_account_id", row.getCwAccId());
                    return ResponseEntity.ok(body);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Get CW account id (and metadata) from SW contractor id
    @GetMapping("/cw-acc-id-from-sw-id/{swId}")
    public ResponseEntity<?> cwForSw(@PathVariable("swId") Long cSwId) {
        return service.findByContractorSwId(cSwId)
                .map(row -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("contractor_sw_id", row.getContractorSwId());
                    body.put("contractor_name", row.getBusinessName());
                    body.put("contractor_email", row.getContractorEmail());
                    body.put("cw_account_id", row.getCwAccId());
                    return ResponseEntity.ok(body);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // --------------------------------------------------------------------
    //  NEW WRITE ENDPOINTS
    // --------------------------------------------------------------------

    // Full upsert of a row
    @PostMapping("/full-upsert")
    public ContractorIdMap upsertFull(@RequestBody ContractorFullUpsertRequest req) {
        return service.upsertFull(
                req.getCwAccId(),
                req.getCSwId(),
                req.getCEmail(),
                req.getBusinessName(),
                req.getCwUserId(),
                req.getActiveChannels(),
                req.getDeactivatedChannels(),
                req.isAiEnabled(),
                req.isAdvancedAiEnabled()
        );
    }

    // Partial update of channels + AI flags only
    @PatchMapping("/status/{cSwId}")
    public ResponseEntity<ContractorIdMap> updateStatus(
            @PathVariable Long cSwId,
            @RequestBody ContractorStatusUpdateRequest req
    ) {
        return service.updateChannelsAndAi(
                        cSwId,
                        req.getActiveChannels(),
                        req.getDeactivatedChannels(),
                        req.getAiEnabled(),
                        req.getAdvancedAiEnabled()
                )
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --------------------------------------------------------------------
    //  READ ENDPOINTS (keyed by c_sw_id)
    // --------------------------------------------------------------------

    @GetMapping("/cw-account/{cwAccId}")
    public ResponseEntity<?> contractorForCwAccount(@PathVariable Long cwAccId) {
        return service.findByCwAccId(cwAccId)
                .map(row -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("contractor_sw_id", row.getContractorSwId());
                    body.put("contractor_name", row.getBusinessName());
                    body.put("contractor_email", row.getContractorEmail());
                    body.put("cw_account_id", row.getCwAccId());
                    return ResponseEntity.ok(body);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/sw-to-cw-account/{cSwId}")
    public ResponseEntity<?> cwAccountForSw(@PathVariable Long cSwId) {
        return service.findByContractorSwId(cSwId)
                .map(row -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("contractor_sw_id", row.getContractorSwId());
                    body.put("contractor_name", row.getBusinessName());
                    body.put("contractor_email", row.getContractorEmail());
                    body.put("cw_account_id", row.getCwAccId());
                    return ResponseEntity.ok(body);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 1) Get current state of contractor
    @GetMapping("/state/{cSwId}")
    public ResponseEntity<?> getState(@PathVariable Long cSwId) {
        return service.findByContractorSwId(cSwId)
                .map(row -> {
                    String[] channels = row.getActiveChannels() != null ? row.getActiveChannels() : new String[0];
                    String[] deactivated = row.getDeactivatedChannels() != null ? row.getDeactivatedChannels() : new String[0];

                    Map<String, Object> body = new HashMap<>();
                    body.put("channels", channels);
                    body.put("ai_enabled", row.isAiEnabled());
                    body.put("advanced_ai_enabled", row.isAdvancedAiEnabled());
                    body.put("deactivated_channels", deactivated);
                    body.put("contractor_name", row.getBusinessName());
                    body.put("contractor_sw_id", row.getContractorSwId());
                    body.put("contractor_email", row.getContractorEmail());
                    return ResponseEntity.ok(body);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 2) Get channels
    @GetMapping("/channels/{cSwId}")
    public ResponseEntity<?> getChannels(@PathVariable Long cSwId) {
        return service.findByContractorSwId(cSwId)
                .map(row -> {
                    String[] channels = row.getActiveChannels() != null ? row.getActiveChannels() : new String[0];
                    Map<String, Object> body = new HashMap<>();
                    body.put("channels", channels);
                    body.put("contractor_name", row.getBusinessName());
                    body.put("contractor_sw_id", row.getContractorSwId());
                    body.put("contractor_email", row.getContractorEmail());
                    return ResponseEntity.ok(body);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 3) Get ai_enabled
    @GetMapping("/ai-enabled/{cSwId}")
    public ResponseEntity<?> getAiEnabled(@PathVariable Long cSwId) {
        return service.findByContractorSwId(cSwId)
                .map(row -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("ai_enabled", row.isAiEnabled());
                    body.put("contractor_name", row.getBusinessName());
                    body.put("contractor_sw_id", row.getContractorSwId());
                    body.put("contractor_email", row.getContractorEmail());
                    return ResponseEntity.ok(body);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 4) Get advanced_ai_enabled
    @GetMapping("/advanced-ai-enabled/{cSwId}")
    public ResponseEntity<?> getAdvancedAiEnabled(@PathVariable Long cSwId) {
        return service.findByContractorSwId(cSwId)
                .map(row -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("advanced_ai_enabled", row.isAdvancedAiEnabled());
                    body.put("contractor_name", row.getBusinessName());
                    body.put("contractor_sw_id", row.getContractorSwId());
                    body.put("contractor_email", row.getContractorEmail());
                    return ResponseEntity.ok(body);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 5) Get deactivated_channels
    @GetMapping("/deactivated-channels/{cSwId}")
    public ResponseEntity<?> getDeactivatedChannels(@PathVariable Long cSwId) {
        return service.findByContractorSwId(cSwId)
                .map(row -> {
                    String[] deactivated = row.getDeactivatedChannels() != null ? row.getDeactivatedChannels() : new String[0];
                    Map<String, Object> body = new HashMap<>();
                    body.put("deactivated_channels", deactivated);
                    body.put("contractor_name", row.getBusinessName());
                    body.put("contractor_sw_id", row.getContractorSwId());
                    body.put("contractor_email", row.getContractorEmail());
                    return ResponseEntity.ok(body);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 6) Get website tokens for specific channels
    @PostMapping("/website-tokens/by-channels")
    public ResponseEntity<Map<String, Object>> getWebsiteTokensForChannels(@RequestBody Map<String, Object> request) {
        Object cSwIdObj = request.get("c_sw_id");
        if (!(cSwIdObj instanceof Number)) {
            return ResponseEntity.badRequest().build();
        }
        Long cSwId = ((Number) cSwIdObj).longValue();

        Object channelsObj = request.get("channels");
        if (!(channelsObj instanceof List<?> channelsList)) {
            return ResponseEntity.badRequest().build();
        }

        var optionalRow = service.findByContractorSwId(cSwId);
        if (optionalRow.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        ContractorIdMap row = optionalRow.get();

        List<String> channels = new java.util.ArrayList<>();
        for (Object o : channelsList) {
            if (o != null) {
                channels.add(o.toString().trim().toUpperCase());
            }
        }

        Map<String, String> channelToToken = service.fetchWebsiteTokensForChannels(row, channels);

        Map<String, Object> body = new HashMap<>();
        body.put("contractor_sw_id", row.getContractorSwId());
        body.put("contractor_name", row.getBusinessName());
        body.put("contractor_email", row.getContractorEmail());
        body.put("channels", channelToToken);
        return ResponseEntity.ok(body);
    }

    // 7) Get all website tokens for an account (all inboxes)
    @PostMapping("/website-tokens/all")
    public ResponseEntity<Map<String, Object>> getAllWebsiteTokens(@RequestBody Map<String, Object> request) {
        Object cSwIdObj = request.get("c_sw_id");
        if (!(cSwIdObj instanceof Number)) {
            return ResponseEntity.badRequest().build();
        }
        Long cSwId = ((Number) cSwIdObj).longValue();

        var optionalRow = service.findByContractorSwId(cSwId);
        if (optionalRow.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        ContractorIdMap row = optionalRow.get();

        Map<String, String> tokens = service.fetchAllWebsiteTokens(row);

        Map<String, Object> body = new HashMap<>();
        body.put("contractor_sw_id", row.getContractorSwId());
        body.put("contractor_name", row.getBusinessName());
        body.put("contractor_email", row.getContractorEmail());
        body.put("website_tokens", tokens);
        return ResponseEntity.ok(body);
    }
}
