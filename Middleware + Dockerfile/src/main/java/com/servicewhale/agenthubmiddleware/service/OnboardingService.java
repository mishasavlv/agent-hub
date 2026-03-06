package com.servicewhale.agenthubmiddleware.service;

import com.servicewhale.agenthubmiddleware.model.ContractorIdMap;
import com.servicewhale.agenthubmiddleware.web.dto.OnboardingRequest;
import com.servicewhale.agenthubmiddleware.web.dto.OnboardingResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OnboardingService {

    private final IdMapService idMapService;
    private final ChatwootClient chatwootClient;
    private final EmailService emailService;
    private final EnterpriseColorService enterpriseColorService;

    private static final Logger log = LoggerFactory.getLogger(OnboardingService.class);

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()-_=+";
    private static final String PASSWORD_CHARS = UPPER + LOWER + DIGITS + SPECIAL;
    private static final int PASSWORD_LENGTH = 8;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    static final Set<String> VALID_CHANNELS = Set.of("BW", "DELTA", "ES", "GEA", "HAIER", "IKO", "NZ", "SOLO_BUTTON");

    static final Map<String, String> CHANNEL_INBOX_NAMES = Map.of(
            "BW", "Bradford White",
            "DELTA", "Delta",
            "ES", "Essency",
            "GEA", "General Electric",
            "HAIER", "Haier",
            "IKO", "IKO",
            "NZ", "Noritz",
            "SOLO_BUTTON", "Website"
    );

    private static final Map<String, String> CHANNEL_WEBSITES = Map.of(
            "ES", "https://dealerlocator.essencyhome.com",
            "BW", "https://contractorfinder.bradfordwhite.com",
            "DELTA", "https://findapro.deltafaucet.com",
            "GEA", "https://contractorfinder.geappliances.com",
            "HAIER", "https://contractorfinder.haierappliances.com",
            "IKO", "https://contractorfinder.iko.com",
            "NZ", "https://contractorfinder.noritz.com"
    );

    public OnboardingService(IdMapService idMapService,
                             ChatwootClient chatwootClient,
                             EmailService emailService,
                             EnterpriseColorService enterpriseColorService) {
        this.idMapService = idMapService;
        this.chatwootClient = chatwootClient;
        this.emailService = emailService;
        this.enterpriseColorService = enterpriseColorService;
    }

    public OnboardingResponse onboard(OnboardingRequest request) {
        log.info("[Onboarding] START c_sw_id={} channels={} c_name={} c_email={} c_website={} ai_enabled={} advanced_ai_enabled={}",
                request.getContractorSwId(),
                request.getChannels(),
                request.getName(),
                request.getEmail(),
                request.getContractorWebsite(),
                request.isAiEnabled(),
                request.isAdvancedAiEnabled());

        Long contractorSwId = request.getContractorSwId();
        String name = request.getName();
        String email = request.getEmail();
        String website = request.getContractorWebsite();
        String websiteColor = request.getWebsiteColor();
        List<String> requestedChannels = Optional.ofNullable(request.getChannels()).orElseGet(List::of);
        boolean aiEnabled = request.isAiEnabled();
        boolean advancedAiEnabled = request.isAdvancedAiEnabled() && aiEnabled; // advanced only if ai is enabled

        Set<String> desiredActiveChannels = requestedChannels.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .map(String::toUpperCase)
                .filter(VALID_CHANNELS::contains)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        log.info("[Onboarding] Desired active channels after normalization: {}", desiredActiveChannels);

        // Load existing mapping if any (used to determine if this is first-time onboarding)
        ContractorIdMap existingMappingAtStart = idMapService
                .findByContractorSwId(contractorSwId)
                .orElse(null);

        boolean isFirstTimeOnboarding = (existingMappingAtStart == null);

        Long accountId = existingMappingAtStart != null
                ? existingMappingAtStart.getCwAccId()
                : idMapService.cwIdForSw(contractorSwId).orElse(null);

        Long cwUserId = existingMappingAtStart != null ? existingMappingAtStart.getCwUserId() : null;

        Set<String> existingActive = new LinkedHashSet<>();
        Set<String> existingDeactivated = new LinkedHashSet<>();
        if (existingMappingAtStart != null) {
            if (existingMappingAtStart.getActiveChannels() != null) {
                existingActive.addAll(Arrays.asList(existingMappingAtStart.getActiveChannels()));
            }
            if (existingMappingAtStart.getDeactivatedChannels() != null) {
                existingDeactivated.addAll(Arrays.asList(existingMappingAtStart.getDeactivatedChannels()));
            }
        }

        log.info("[Onboarding] Existing mapping contractorSwId={} accountId={} active={} deactivated={}",
                contractorSwId, accountId, existingActive, existingDeactivated);

        // First-time onboarding: create account, user, webhook, base automation rule
        String generatedPassword = null;
        if (accountId == null) {
            generatedPassword = generateRandomPassword();
            log.info("[Onboarding] New contractor: creating account & user c_sw_id={} name={} website={}",
                    contractorSwId, name, website);

            accountId = chatwootClient.createAccount(name, website);
            long userId = chatwootClient.createUser(name, email, generatedPassword);
            chatwootClient.attachUserToAccount(accountId, userId);
            chatwootClient.createWebhookSubscription(accountId);
            //commented out for now ; but was meant to create the inbox auto assignment rule
            //chatwootClient.createAutomationRule(accountId, userId);

            cwUserId = userId;

            // Initialize DB row with empty channels; will be updated after inboxes
            idMapService.upsertFull(
                    accountId,
                    contractorSwId,
                    email,
                    name,
                    cwUserId,
                    new String[]{},
                    new String[]{},
                    aiEnabled,
                    advancedAiEnabled
            );
        }

        if (cwUserId == null) {
            log.warn("[Onboarding] Existing contractor missing cwUserId; cannot attach to inboxes safely. c_sw_id={} accountId={}", contractorSwId, accountId);
        }

        // Determine which channels to add/remove
        Set<String> channelsToAdd = new LinkedHashSet<>(desiredActiveChannels);
        channelsToAdd.removeAll(existingActive);

        Set<String> channelsToKeep = new LinkedHashSet<>(desiredActiveChannels);
        channelsToKeep.retainAll(existingActive);

        Set<String> channelsToRemove = new LinkedHashSet<>(existingActive);
        channelsToRemove.removeAll(desiredActiveChannels);

        log.info("[Onboarding] Channel diff for c_sw_id={}: add={} keep={} remove={}",
                contractorSwId, channelsToAdd, channelsToKeep, channelsToRemove);

        List<Map<String, Object>> inboxes = chatwootClient.listInboxes(accountId);
        Map<String, Map<String, Object>> inboxByName = new HashMap<>();
        for (Map<String, Object> inbox : inboxes) {
            Object nameObj = inbox.get("name");
            if (nameObj instanceof String inboxName) {
                inboxByName.put(inboxName, inbox);
            }
        }

        // Helper to build key <c_sw_id>_<channel_id>
        java.util.function.Function<String, String> keyFn = ch -> contractorSwId + "_" + ch;

        Map<String, String> newChannelsTokens = new LinkedHashMap<>();
        Map<String, String> channelsToDeactivateTokens = new LinkedHashMap<>();

        // For channels to add: create inboxes if missing, add agent, create per-inbox automation rule when not SOLO_BUTTON
        for (String ch : channelsToAdd) {
            String inboxName = CHANNEL_INBOX_NAMES.getOrDefault(ch, ch);
            Map<String, Object> existingInbox = inboxByName.get(inboxName);
            Long inboxId;
            String websiteToken;

            boolean createdNewInbox = false;

            if (existingInbox == null) {
                String widgetColor;
                String inboxWebsiteUrl;
                if ("SOLO_BUTTON".equals(ch)) {
                    widgetColor = websiteColor;
                    inboxWebsiteUrl = website; // contractor website from request
                } else {
                    widgetColor = enterpriseColorService.getColorForChannelCode(ch);
                    inboxWebsiteUrl = CHANNEL_WEBSITES.get(ch);
                }
                Map<String, Object> created = chatwootClient.createInbox(
                        accountId,
                        inboxName,
                        name,
                        inboxWebsiteUrl,
                        widgetColor,
                        name
                );
                inboxId = ((Number) created.get("id")).longValue();
                websiteToken = (String) created.get("website_token");
                log.info("[Onboarding] Created inbox for channel={} inboxId={} token={}", ch, inboxId, websiteToken);

                inboxByName.put(inboxName, created);
                createdNewInbox = true;
            } else {
                inboxId = ((Number) existingInbox.get("id")).longValue();
                websiteToken = (String) existingInbox.get("website_token");
                log.info("[Onboarding] Reusing existing inbox for channel={} inboxId={} token={}", ch, inboxId, websiteToken);
            }

            if (cwUserId != null && inboxId != null) {
                chatwootClient.addAgentToInbox(accountId, inboxId, cwUserId);
            }

            // Only create the per-inbox automation rule once, when the enterprise inbox is first created
            if (!"SOLO_BUTTON".equals(ch) && inboxId != null && createdNewInbox) {
                chatwootClient.createInboxAutomationRule(accountId, inboxId, inboxName);
            }

            if (websiteToken != null) {
                newChannelsTokens.put(keyFn.apply(ch), websiteToken);
            }
        }

        for (String ch : channelsToRemove) {
            String inboxName = CHANNEL_INBOX_NAMES.getOrDefault(ch, ch);
            Map<String, Object> inbox = inboxByName.get(inboxName);
            if (inbox != null) {
                Object tokenObj = inbox.get("website_token");
                if (tokenObj instanceof String token) {
                    channelsToDeactivateTokens.put(keyFn.apply(ch), token);
                }
            }
        }

        // Compute new DB state
        Set<String> newActive = new LinkedHashSet<>(desiredActiveChannels);
        Set<String> newDeactivated = new LinkedHashSet<>(existingDeactivated);

        newDeactivated.removeAll(newActive);

        // Add channels we are removing in this call to deactivated set
        newDeactivated.addAll(channelsToRemove);

        // Upsert DB with new state
        idMapService.upsertFull(
                accountId,
                contractorSwId,
                email,
                name,
                cwUserId,
                newActive.toArray(new String[0]),
                newDeactivated.toArray(new String[0]),
                aiEnabled,
                advancedAiEnabled
        );

        log.info("[Onboarding] COMPLETE c_sw_id={} accountId={} activeChannels={} deactivatedChannels={} newTokens={} deactivateTokens={} aiEnabled={} advancedAiEnabled={}",
                contractorSwId,
                accountId,
                newActive,
                newDeactivated,
                newChannelsTokens,
                channelsToDeactivateTokens,
                aiEnabled,
                advancedAiEnabled);

        // Build response first
        OnboardingResponse response = new OnboardingResponse(
                name,
                email,
                contractorSwId,
                website,
                new ArrayList<>(newActive),
                new ArrayList<>(newDeactivated),
                aiEnabled,
                advancedAiEnabled,
                newChannelsTokens,
                channelsToDeactivateTokens,
                generatedPassword
        );

        // Only after everything succeeds, send OTP email if this was first-time onboarding
        if (isFirstTimeOnboarding && generatedPassword != null) {
            emailService.sendOneTimePasswordEmail(email, name, generatedPassword);
        }

        return response;
    }

    private String generateRandomPassword() {
        int length = Math.max(PASSWORD_LENGTH, 6);

        List<Character> chars = new ArrayList<>();
        chars.add(UPPER.charAt(SECURE_RANDOM.nextInt(UPPER.length())));
        chars.add(LOWER.charAt(SECURE_RANDOM.nextInt(LOWER.length())));
        chars.add(DIGITS.charAt(SECURE_RANDOM.nextInt(DIGITS.length())));
        chars.add(SPECIAL.charAt(SECURE_RANDOM.nextInt(SPECIAL.length())));

        while (chars.size() < length) {
            chars.add(PASSWORD_CHARS.charAt(SECURE_RANDOM.nextInt(PASSWORD_CHARS.length())));
        }

        Collections.shuffle(chars, SECURE_RANDOM);

        StringBuilder sb = new StringBuilder(length);
        for (char c : chars) {
            sb.append(c);
        }
        return sb.toString();
    }
}
