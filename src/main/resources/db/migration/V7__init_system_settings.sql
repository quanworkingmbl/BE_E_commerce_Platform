CREATE TABLE system_settings (
    setting_key   VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(500) NOT NULL,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO system_settings (setting_key, setting_value) VALUES
    ('site_name', 'E-Commerce Platform'),
    ('support_email', 'support@ecommerce.com'),
    ('payment_expiry_minutes', '15'),
    ('low_stock_default_threshold', '10');
