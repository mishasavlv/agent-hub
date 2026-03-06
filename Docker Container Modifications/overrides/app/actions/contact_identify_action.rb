class ContactIdentifyAction
  include UrlHelper
  pattr_initialize [:contact!, :params!, { retain_original_contact_name: false, discard_invalid_attrs: false }]

  def perform
    @attributes_to_update = [:identifier, :name, :email, :phone_number]

    ActiveRecord::Base.transaction do
      merge_if_existing_identified_contact
      merge_if_existing_email_contact
      merge_if_existing_phone_number_contact
      update_contact
    end
    @contact
  end

  private

  def account
    @account ||= @contact.account
  end

  def merge_if_existing_identified_contact
    return unless merge_contacts?(existing_identified_contact, :identifier)

    process_contact_merge(existing_identified_contact)
  end

  def merge_if_existing_email_contact
    return unless merge_contacts?(existing_email_contact, :email)

    process_contact_merge(existing_email_contact)
  end

  def merge_if_existing_phone_number_contact
    return unless merge_contacts?(existing_phone_number_contact, :phone_number)
    return unless mergable_phone_contact?

    process_contact_merge(existing_phone_number_contact)
  end

  def process_contact_merge(mergee_contact)
    @contact = merge_contact(mergee_contact, @contact)
    @attributes_to_update.delete(:name) if retain_original_contact_name
  end

  def existing_identified_contact
    return if params[:identifier].blank?

    @existing_identified_contact ||= account.contacts.find_by(identifier: params[:identifier])
  end

  def existing_email_contact
    return if params[:email].blank?

    @existing_email_contact ||= account.contacts.from_email(params[:email])
  end

  def existing_phone_number_contact
    return if params[:phone_number].blank?

    @existing_phone_number_contact ||= account.contacts.find_by(phone_number: params[:phone_number])
  end

  def merge_contacts?(existing_contact, key)
    return if existing_contact.blank?
    return true if params[:identifier].blank?

    if existing_contact.identifier.present? && existing_contact.identifier != params[:identifier]
      @attributes_to_update.delete(key)
      return false
    end

    true
  end

  def mergable_phone_contact?
    return true if params[:email].blank?

    if existing_phone_number_contact.email.present? && existing_phone_number_contact.email != params[:email]
      @attributes_to_update.delete(:phone_number)
      return false
    end
    true
  end

  def update_contact
    @contact.attributes = params.slice(*@attributes_to_update).reject { |_k, v| v.blank? }
                                .merge({ custom_attributes: custom_attributes, additional_attributes: additional_attributes })
    @contact.discard_invalid_attrs if discard_invalid_attrs
    @contact.save!
    enqueue_avatar_job
  end

  def enqueue_avatar_job
    return unless params[:avatar_url].present? && !@contact.avatar.attached?
    return unless url_valid?(params[:avatar_url])

    Avatar::AvatarFromUrlJob.perform_later(@contact, params[:avatar_url])
  end

  def merge_contact(base_contact, merge_contact)
    return base_contact if base_contact.id == merge_contact.id

    ContactMergeAction.new(
      account: account,
      base_contact: base_contact,
      mergee_contact: merge_contact
    ).perform
  end

  def custom_attributes
    return @contact.custom_attributes if params[:custom_attributes].blank?

    (@contact.custom_attributes || {}).deep_merge(params[:custom_attributes].stringify_keys)
  end

  def additional_attributes
    direct_prechat = {
      name: params[:name],
      email: params[:email],
      phone_number: params[:phone_number]
    }.compact

    nested_raw = params[:additional_attributes].is_a?(Hash) ? params[:additional_attributes] : {}
    nested_prechat_raw = nested_raw['prechat'] || nested_raw[:prechat] || {}

    nested_prechat = {
      name: nested_prechat_raw['name'] || nested_prechat_raw[:name],
      email: nested_prechat_raw['email'] || nested_prechat_raw[:email],
      phone_number: nested_prechat_raw['phone_number'] || nested_prechat_raw[:phone_number]
    }.compact

    prechat_snapshot = direct_prechat.presence || nested_prechat

    Rails.logger.info("[ContactIdentifyAction] prechat_snapshot=#{prechat_snapshot.inspect} contact_id=#{@contact.id}")

    base_attrs = (@contact.additional_attributes || {})

    incoming_attrs = params[:additional_attributes].is_a?(Hash) ? params[:additional_attributes].stringify_keys : {}
    merged = base_attrs.deep_merge(incoming_attrs)

    if prechat_snapshot.present?
      merged = merged.deep_merge({ 'prechat_input' => {
        'name' => prechat_snapshot[:name],
        'email' => prechat_snapshot[:email],
        'phone_number' => prechat_snapshot[:phone_number]
      }.compact })
    end

    Rails.logger.info("[ContactIdentifyAction] merged_additional_attributes=#{merged.inspect} contact_id=#{@contact.id}")

    merged
  end

end
