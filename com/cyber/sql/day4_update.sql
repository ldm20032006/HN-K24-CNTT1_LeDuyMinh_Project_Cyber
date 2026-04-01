USE cyber_game;

CREATE TABLE IF NOT EXISTS wallet_transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    booking_id INT NULL,
    type VARCHAR(30) NOT NULL,
    amount DOUBLE NOT NULL,
    description VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

INSERT INTO wallet_transactions(user_id, booking_id, type, amount, description, created_at)
SELECT u.id, NULL, 'TOPUP', u.balance, 'So du khoi tao truoc ngay 4', NOW()
FROM users u
WHERE u.balance > 0
  AND NOT EXISTS (
      SELECT 1
      FROM wallet_transactions wt
      WHERE wt.user_id = u.id
        AND wt.type = 'TOPUP'
        AND wt.booking_id IS NULL
  );
