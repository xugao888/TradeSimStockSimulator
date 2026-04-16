CREATE DATABASE tradesim_db;
CREATE TABLE Users(
UserID int,
Username varchar(255),
Password_hash varchar(255),
Balance decimal(255),
PRIMARY KEY (UserID)
);

CREATE TABLE Stocks(
StockID int,
Symbol varchar(255),
Company_name varchar(255),
Current_price decimal(255),
PRIMARY KEY (StockID)
);

CREATE TABLE Portfolios(
UserID int,
StockID int,
Quantity decimal(255),
Foreign KEY (UserID) REFERENCES Users(UserID), 
Foreign KEY (StockID) REFERENCES Stocks(StockID)
);

CREATE TABLE Transactions(
TransactionID int,
UserID int,
StockID int,
Transaction_type enum('buy', 'sell'),
Execution_price decimal(255),
Execution_time datetime,
Foreign KEY (UserID) REFERENCES Users(UserID), 
Foreign KEY (StockID) REFERENCES Stocks(StockID)
);

