-- Smart Expense Tracker Database Initialization
-- PostgreSQL 15+

-- Create database (run this separately if needed)
-- CREATE DATABASE expense_tracker;

-- Connect to the database
-- \c expense_tracker;

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Users table
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- Categories table
CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    color VARCHAR(7) DEFAULT '#3B82F6', -- Default blue color
    icon VARCHAR(50),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(name, user_id)
);

-- Default categories (system-wide)
INSERT INTO categories (id, name, description, color, icon, user_id) VALUES
(uuid_generate_v4(), 'Food & Dining', 'Restaurants, groceries, and food delivery', '#EF4444', 'utensils', NULL),
(uuid_generate_v4(), 'Transportation', 'Gas, public transport, rideshare', '#3B82F6', 'car', NULL),
(uuid_generate_v4(), 'Shopping', 'Clothing, electronics, general shopping', '#8B5CF6', 'shopping-bag', NULL),
(uuid_generate_v4(), 'Entertainment', 'Movies, games, hobbies', '#EC4899', 'gamepad-2', NULL),
(uuid_generate_v4(), 'Healthcare', 'Medical expenses, insurance', '#10B981', 'heart-pulse', NULL),
(uuid_generate_v4(), 'Utilities', 'Electricity, water, internet, phone', '#F59E0B', 'zap', NULL),
(uuid_generate_v4(), 'Housing', 'Rent, mortgage, maintenance', '#6366F1', 'home', NULL),
(uuid_generate_v4(), 'Education', 'Books, courses, tuition', '#06B6D4', 'graduation-cap', NULL),
(uuid_generate_v4(), 'Travel', 'Vacations, business trips', '#84CC16', 'plane', NULL),
(uuid_generate_v4(), 'Other', 'Miscellaneous expenses', '#6B7280', 'ellipsis-h', NULL);

-- Expenses table
CREATE TABLE expenses (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id UUID NOT NULL REFERENCES categories(id) ON DELETE RESTRICT,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    amount DECIMAL(10,2) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) DEFAULT 'USD',
    expense_date DATE NOT NULL,
    payment_method VARCHAR(50),
    location VARCHAR(200),
    receipt_url VARCHAR(500),
    tags TEXT[],
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Reports table
CREATE TABLE reports (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    report_type VARCHAR(50) NOT NULL, -- 'monthly', 'yearly', 'custom'
    report_name VARCHAR(200) NOT NULL,
    report_data JSONB NOT NULL,
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    file_path VARCHAR(500),
    file_size BIGINT,
    status VARCHAR(20) DEFAULT 'completed' -- 'pending', 'completed', 'failed'
);

-- Create indexes for better performance
CREATE INDEX idx_expenses_user_id ON expenses(user_id);
CREATE INDEX idx_expenses_category_id ON expenses(category_id);
CREATE INDEX idx_expenses_date ON expenses(expense_date);
CREATE INDEX idx_expenses_user_date ON expenses(user_id, expense_date);
CREATE INDEX idx_categories_user_id ON categories(user_id);
CREATE INDEX idx_reports_user_id ON reports(user_id);
CREATE INDEX idx_reports_type ON reports(report_type);

-- Create updated_at trigger function
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers for updated_at
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_categories_updated_at BEFORE UPDATE ON categories
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_expenses_updated_at BEFORE UPDATE ON expenses
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Create view for expense summary
CREATE VIEW expense_summary AS
SELECT 
    e.user_id,
    e.category_id,
    c.name as category_name,
    c.color as category_color,
    DATE_TRUNC('month', e.expense_date) as month,
    COUNT(*) as transaction_count,
    SUM(e.amount) as total_amount,
    AVG(e.amount) as avg_amount
FROM expenses e
JOIN categories c ON e.category_id = c.id
GROUP BY e.user_id, e.category_id, c.name, c.color, DATE_TRUNC('month', e.expense_date);

-- Insert sample data for testing (optional)
-- This can be removed in production

-- Sample user (password: password123)
INSERT INTO users (id, username, email, password_hash, first_name, last_name) VALUES
('550e8400-e29b-41d4-a716-446655440000', 'demo_user', 'demo@example.com', 
 '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Demo', 'User');

-- Sample user-specific categories
INSERT INTO categories (name, description, color, icon, user_id) VALUES
('Coffee', 'Daily coffee expenses', '#8B4513', 'coffee', '550e8400-e29b-41d4-a716-446655440000'),
('Gym', 'Fitness and health expenses', '#FF6B6B', 'dumbbell', '550e8400-e29b-41d4-a716-446655440000');

-- Sample expenses
INSERT INTO expenses (user_id, category_id, title, description, amount, expense_date, payment_method) VALUES
('550e8400-e29b-41d4-a716-446655440000', 
 (SELECT id FROM categories WHERE name = 'Food & Dining' AND user_id IS NULL LIMIT 1),
 'Lunch at Chipotle', 'Burrito bowl with guacamole', 12.50, CURRENT_DATE - INTERVAL '1 day', 'Credit Card'),
('550e8400-e29b-41d4-a716-446655440000',
 (SELECT id FROM categories WHERE name = 'Transportation' AND user_id IS NULL LIMIT 1),
 'Uber ride', 'Airport to home', 35.00, CURRENT_DATE - INTERVAL '2 days', 'Credit Card'),
('550e8400-e29b-41d4-a716-446655440000',
 (SELECT id FROM categories WHERE name = 'Coffee' AND user_id = '550e8400-e29b-41d4-a716-446655440000' LIMIT 1),
 'Starbucks', 'Venti latte', 5.75, CURRENT_DATE, 'Mobile Payment');

-- Grant permissions (adjust as needed for your setup)
-- GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO your_app_user;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO your_app_user;
