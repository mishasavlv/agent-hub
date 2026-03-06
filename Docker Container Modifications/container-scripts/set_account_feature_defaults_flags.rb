# scripts/set_account_feature_defaults_flags.rb
# Usage (inside container):
#   bundle exec rails runner scripts/set_account_feature_defaults_flags.rb
#
# This script:
# - Finds InstallationConfig['ACCOUNT_LEVEL_FEATURE_DEFAULTS']
# - Keeps the order and all keys (display_name, help_url, etc.)
# - Only changes `enabled` to match the desired mapping below.

# Desired enabled state by feature name
DESIRED_ENABLED = {
  # from the target YAML / your N/Y list

  'inbound_emails'                  => true,
  'channel_email'                   => true,
  'channel_facebook'                => false,  # Facebook Channel N
  'channel_twitter'                 => true,
  'ip_lookup'                       => true,
  'disable_branding'                => false,
  'email_continuity_on_api_channel' => false,  # Email Continuity on API Channel N
  'help_center'                     => true,   # Help center Y
  'agent_bots'                      => false,  # Agent Bots N
  'macros'                          => true,   # macros Y
  'agent_management'                => true,   # Agent Management Y
  'team_management'                 => true,   # Team Management Y
  'inbox_management'                => true,
  'labels'                          => true,   # labels Y
  'custom_attributes'               => true,   # Custom Attributes Y
  'automations'                     => false,  # Automation Rules N
  'canned_responses'                => true,
  'integrations'                    => false,  # Integrations N
  'voice_recorder'                  => true,
  'mobile_v2'                       => false,
  'channel_website'                 => true,
  'campaigns'                       => true,   # Campaigns Y
  'reports'                         => true,
  'crm'                             => true,
  'auto_resolve_conversations'      => false,  # Auto Resolve Conversations N
  'custom_reply_email'              => false,
  'custom_reply_domain'             => false,  # Custom Reply Domain N
  'audit_logs'                      => false,
  'response_bot'                    => false,
  'message_reply_to'                => false,
  'insert_article_in_reply'         => false,
  'inbox_view'                      => false,
  'sla'                             => false,
  'help_center_embedding_search'    => false,
  'linear_integration'              => false,  # Linear Integration N
  'captain_integration'             => false,
  'custom_roles'                    => false,
  'chatwoot_v4'                     => true,
  'report_v4'                       => true,
  'contact_chatwoot_support_team'   => true,
  'shopify_integration'             => false,
  'search_with_gin'                 => false,
  'channel_instagram'               => false,
  'crm_integration'                 => false,  # CRM Integration N
  'channel_voice'                   => false,
  'notion_integration'              => false,
  'captain_integration_v2'          => false,
  'whatsapp_embedded_signup'        => false,
  'whatsapp_campaign'               => false,  # Whatsapp campaign N
  'crm_v2'                          => false,
  'assignment_v2'                   => false,
  'twilio_content_templates'        => false,
  'advanced_search'                 => false,
  'saml'                            => false,
  'advanced_search_indexing'        => false,
  'reply_mailer_migration'          => false,
  'quoted_email_reply'              => true,   # Quoted Email Reply Y
  'companies'                       => false
}.freeze

config = InstallationConfig.find_by(name: 'ACCOUNT_LEVEL_FEATURE_DEFAULTS')

if config.nil?
  puts 'No INSTALLATION_CONFIG row named ACCOUNT_LEVEL_FEATURE_DEFAULTS found.'
  exit 1
end

original_value = config.value || []
unless original_value.is_a?(Array)
  puts 'Unexpected config.value format; expected an Array.'
  exit 1
end

updated_value = original_value.map do |entry|
  # entry is an ActiveSupport::HashWithIndifferentAccess
  name = entry[:name].to_s

  if DESIRED_ENABLED.key?(name)
    # Only flip the enabled flag; keep everything else
    entry.merge(enabled: DESIRED_ENABLED[name])
  else
    # Leave completely untouched if not in our mapping
    entry
  end
end

config.value = updated_value
config.locked = true if config.locked.nil?
config.save!

enabled_names = config.value.select { |f| f[:enabled] }.map { |f| f[:name] }

puts 'Updated ACCOUNT_LEVEL_FEATURE_DEFAULTS.enabled flags.'
puts "Now enabled by default (#{enabled_names.size}):"
puts enabled_names.join(', ')

