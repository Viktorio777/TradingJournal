
USE master;
GO

IF DB_ID('tradingjournal') IS NOT NULL
BEGIN
    ALTER DATABASE tradingjournal SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE tradingjournal;
END
GO

CREATE DATABASE tradingjournal;
GO

USE tradingjournal;
GO

CREATE TABLE instruments (
    id     INT IDENTITY(1,1) PRIMARY KEY,
    symbol VARCHAR(20)  NOT NULL UNIQUE,
    name   VARCHAR(100) NULL
);
GO

CREATE TABLE trades (
    id            INT IDENTITY(1,1) PRIMARY KEY,
    instrument_id INT NOT NULL
        REFERENCES instruments(id),
    direction     VARCHAR(4) NOT NULL
        CHECK (direction IN ('BUY', 'SELL')),
    entry_price   DECIMAL(18,5) NOT NULL,
    exit_price    DECIMAL(18,5) NOT NULL,
    qty           INT   NOT NULL CHECK (qty > 0),
    trade_date    DATE  NOT NULL,
    notes         NVARCHAR(200) NULL
);
GO

INSERT INTO instruments (symbol, name) VALUES
('EURUSD', 'Euro / US Dollar'),
('AAPL',   'Apple Inc.'),
('BTCUSD', 'Bitcoin / US Dollar');
GO

INSERT INTO trades
    (instrument_id, direction, entry_price, exit_price, qty, trade_date, notes)
VALUES
(1, 'BUY',  1.0800, 1.0850, 1000, '2026-11-03', N'Пробив на ниво'),
(2, 'BUY',  185.50, 183.20, 10,   '2026-11-05', N'Стоп загуба'),
(3, 'SELL', 42000,  41200,  1,    '2026-11-10', N'Откат от съпротива');
GO


CREATE VIEW v_trades AS
SELECT t.id,
       i.symbol,
       t.direction,
       t.entry_price,
       t.exit_price,
       t.qty,
       t.trade_date,
       CASE WHEN t.direction = 'BUY'
            THEN (t.exit_price - t.entry_price) * t.qty
            ELSE (t.entry_price - t.exit_price) * t.qty
       END AS profit,
       t.notes
FROM trades t
JOIN instruments i ON i.id = t.instrument_id;
GO

SELECT * FROM v_trades ORDER BY id;
GO