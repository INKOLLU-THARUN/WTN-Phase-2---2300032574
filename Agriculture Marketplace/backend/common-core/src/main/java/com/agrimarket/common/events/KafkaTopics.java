package com.agrimarket.common.events;

public final class KafkaTopics {
    private KafkaTopics() {}

    public static final String USER_REGISTERED = "agri.user.registered";
    public static final String PRODUCT_CREATED = "agri.product.created";
    public static final String PRODUCT_UPDATED = "agri.product.updated";
    public static final String STOCK_RESERVED = "agri.stock.reserved";
    public static final String STOCK_RELEASED = "agri.stock.released";
    public static final String ORDER_PLACED = "agri.order.placed";
    public static final String PAYMENT_INITIATED = "agri.payment.initiated";
    public static final String PAYMENT_SUCCESSFUL = "agri.payment.successful";
    public static final String PAYMENT_FAILED = "agri.payment.failed";
    public static final String TRANSPORT_QUOTE_RECEIVED = "agri.logistics.quote.received";
    public static final String SHIPMENT_BOOKED = "agri.logistics.shipment.booked";
    public static final String DELIVERY_STATUS_UPDATED = "agri.logistics.delivery.updated";
    public static final String LISTING_ERROR_DETECTED = "agri.ai.listing.error";
    public static final String USER_CORRECTION_REQUIRED = "agri.admin.user.correction";
    public static final String NOTIFICATION_REQUESTED = "agri.notification.requested";
}
