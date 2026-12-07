INSERT INTO users (email, password, nickname)
VALUES ('user@example.com', '{noop}12345678', '머니플로워');

INSERT INTO categories (user_id, name, type, color_code, icon) VALUES
(1, '식비', 'EXPENSE', '#EF4444', 'utensils'),
(1, '교통', 'EXPENSE', '#3B82F6', 'bus'),
(1, '쇼핑', 'EXPENSE', '#8B5CF6', 'shopping-bag'),
(1, '급여', 'INCOME', '#10B981', 'wallet');

INSERT INTO payment_methods (user_id, name, type, is_active) VALUES
(1, '현금', 'CASH', TRUE),
(1, '신한카드', 'CREDIT_CARD', TRUE),
(1, '토스뱅크', 'ACCOUNT', TRUE);

INSERT INTO budgets (user_id, year_month, target_amount)
VALUES (1, '2026-12', 1500000);

INSERT INTO transactions (user_id, category_id, payment_method_id, type, amount, transaction_date, memo) VALUES
(1, 4, 3, 'INCOME', 3500000, '2026-12-01', '12월 월급'),
(1, 1, 2, 'EXPENSE', 12000, '2026-12-01', '점심 김치찌개'),
(1, 2, 3, 'EXPENSE', 1500, '2026-12-01', '지하철 출근'),
(1, 3, 2, 'EXPENSE', 48000, '2026-11-30', '겨울 장갑 구매');
