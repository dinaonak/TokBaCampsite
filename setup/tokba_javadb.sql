-- 1. User 
CREATE TABLE "User" (
    UserID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    fullName VARCHAR(120) NOT NULL,
    phoneNumber VARCHAR(30),
    identityNumber VARCHAR(40),
    PRIMARY KEY (UserID)
);

-- 2. Staff
CREATE TABLE Staff (
    UserID INT NOT NULL,
    position VARCHAR(80),
    PRIMARY KEY (UserID),
    CONSTRAINT fk_staff_user FOREIGN KEY (UserID) REFERENCES "User"(UserID) ON DELETE CASCADE
);

-- 3. Admin 
CREATE TABLE Admin (
    UserID INT NOT NULL,
    adminLevel INT DEFAULT 1,
    PRIMARY KEY (UserID),
    CONSTRAINT fk_admin_user FOREIGN KEY (UserID) REFERENCES "User"(UserID) ON DELETE CASCADE
);

-- 4. Customer
CREATE TABLE Customer (
    UserID INT NOT NULL,
    address VARCHAR(255),
    PRIMARY KEY (UserID),
    CONSTRAINT fk_customer_user FOREIGN KEY (UserID) REFERENCES "User"(UserID) ON DELETE CASCADE
);

-- 5. Accommodation
CREATE TABLE Accommodation (
    accommodationID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    name VARCHAR(80) NOT NULL,
    type VARCHAR(30) NOT NULL,
    mapXPosition DOUBLE DEFAULT 50.0,
    mapYPosition DOUBLE DEFAULT 50.0,
    maxCapacity INT NOT NULL,
    pricePerNight DOUBLE NOT NULL,
    plotSize VARCHAR(60),
    imageAttachment VARCHAR(255),
    status VARCHAR(20) DEFAULT 'Active',
    PRIMARY KEY (accommodationID)
);

-- 6. Utility
CREATE TABLE Utility (
    utilityID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    name VARCHAR(100) NOT NULL,
    fee DOUBLE NOT NULL,
    notes VARCHAR(255),
    status VARCHAR(20) DEFAULT 'Active',
    maxQuantity INT DEFAULT 2,
    PRIMARY KEY (utilityID)
);

-- 7. Reservation
CREATE TABLE Reservation (
    reservationID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1001, INCREMENT BY 1),
    customerID INT NOT NULL,
    adminID INT,
    accommodationID INT,
    utilityID INT,
    reservationDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    checkInDate DATE NOT NULL,
    checkOutDate DATE NOT NULL,
    totalPax INT NOT NULL,
    adults INT DEFAULT 1,
    kids INT DEFAULT 0,
    plotNo VARCHAR(150),
    addOn VARCHAR(255),
    addOnQty INT DEFAULT 0,
    addOnStartDate DATE,
    addOnEndDate DATE,
    pricingTotal DOUBLE NOT NULL,
    amountPaid DOUBLE DEFAULT 0,
    reservationStatus VARCHAR(30) DEFAULT 'Pending',
    paymentStatus VARCHAR(30) DEFAULT 'Pending',
    fbAddress VARCHAR(150),
    carRegNo VARCHAR(30),
    paymentTier VARCHAR(30) DEFAULT 'full',
    rejectReason VARCHAR(500),
    PRIMARY KEY (reservationID),
    CONSTRAINT fk_res_customer FOREIGN KEY (customerID) REFERENCES Customer(UserID),
    CONSTRAINT fk_res_admin FOREIGN KEY (adminID) REFERENCES Admin(UserID),
    CONSTRAINT fk_res_acc FOREIGN KEY (accommodationID) REFERENCES Accommodation(accommodationID),
    CONSTRAINT fk_res_util FOREIGN KEY (utilityID) REFERENCES Utility(utilityID)
);

-- 8. Payment
CREATE TABLE Payment (
    paymentID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    reservationID INT NOT NULL,
    paymentDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    paymentTier VARCHAR(30) NOT NULL,
    amount DOUBLE DEFAULT 0,
    receiptFile VARCHAR(255),
    PRIMARY KEY (paymentID),
    CONSTRAINT fk_pay_res FOREIGN KEY (reservationID) REFERENCES Reservation(reservationID) ON DELETE CASCADE
);

-- 9. Review
CREATE TABLE Review (
    reviewID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    reservationID INT NOT NULL UNIQUE,
    starRating INT NOT NULL,
    description VARCHAR(1000),
    reviewDate DATE,
    verified SMALLINT DEFAULT 1,
    hidden SMALLINT DEFAULT 0,
    PRIMARY KEY (reviewID),
    CONSTRAINT fk_rev_res FOREIGN KEY (reservationID) REFERENCES Reservation(reservationID) ON DELETE CASCADE
);

-- 10. Announcement
CREATE TABLE Announcement (
    announcementID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    adminID INT NOT NULL,
    titleHeader VARCHAR(180) NOT NULL,
    content VARCHAR(2000) NOT NULL,
    announcementType VARCHAR(60) NOT NULL,
    publicationDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    imageAttachment VARCHAR(255),
    status VARCHAR(20) DEFAULT 'Active',
    PRIMARY KEY (announcementID),
    CONSTRAINT fk_ann_admin FOREIGN KEY (adminID) REFERENCES Admin(UserID)
);

-- 11. FAQ
CREATE TABLE FAQ (
    faqID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    category VARCHAR(60),
    questionKeyword VARCHAR(255) NOT NULL,
    simulatedAnswerText VARCHAR(1000) NOT NULL,
    PRIMARY KEY (faqID)
);

-- 12. Inquiry
CREATE TABLE Inquiry (
    inquiryID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    customerID INT NOT NULL,
    adminID INT,
    faqID INT,
    inquiryDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    inquiryType VARCHAR(60),
    inquiryMessage VARCHAR(1000) NOT NULL,
    priorityCategory VARCHAR(30) DEFAULT 'Normal',
    inquiryStatus VARCHAR(30) DEFAULT 'Open',
    PRIMARY KEY (inquiryID),
    CONSTRAINT fk_inq_cust FOREIGN KEY (customerID) REFERENCES Customer(UserID),
    CONSTRAINT fk_inq_admin FOREIGN KEY (adminID) REFERENCES Admin(UserID),
    CONSTRAINT fk_inq_faq FOREIGN KEY (faqID) REFERENCES FAQ(faqID)
);

-- 13. Response
CREATE TABLE Response (
    responseID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    inquiryID INT NOT NULL,
    adminID INT,
    responseMessage VARCHAR(1000) NOT NULL,
    responseDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (responseID),
    CONSTRAINT fk_resp_inq FOREIGN KEY (inquiryID) REFERENCES Inquiry(inquiryID) ON DELETE CASCADE,
    CONSTRAINT fk_resp_admin FOREIGN KEY (adminID) REFERENCES Admin(UserID)
);

-- 14. Complaint
CREATE TABLE Complaint (
    complaintID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    reservationID INT,
    adminID INT,
    customerID INT,
    customerName VARCHAR(120),
    campsiteLocation VARCHAR(120) NOT NULL,
    incidentDate DATE NOT NULL,
    category VARCHAR(80) NOT NULL,
    evidencePhoto VARCHAR(255),
    description VARCHAR(1000) NOT NULL,
    urgencyLevel VARCHAR(30) NOT NULL,
    adminResponse VARCHAR(1000),
    status VARCHAR(30) DEFAULT 'Pending',
    PRIMARY KEY (complaintID),
    CONSTRAINT fk_comp_res FOREIGN KEY (reservationID) REFERENCES Reservation(reservationID),
    CONSTRAINT fk_comp_admin FOREIGN KEY (adminID) REFERENCES Admin(UserID)
);

-- 15. MaintenanceTask
CREATE TABLE MaintenanceTask (
    maintenanceID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    staffID INT,
    adminID INT,
    complaintID INT,
    targetType VARCHAR(80),
    category VARCHAR(80) NOT NULL,
    priorityLevel VARCHAR(30) NOT NULL,
    targetScheduledDate DATE NOT NULL,
    taskDescription VARCHAR(1000) NOT NULL,
    executionStatus VARCHAR(30) DEFAULT 'Pending',
    historyLog VARCHAR(2000),
    PRIMARY KEY (maintenanceID),
    CONSTRAINT fk_mt_staff FOREIGN KEY (staffID) REFERENCES Staff(UserID),
    CONSTRAINT fk_mt_admin FOREIGN KEY (adminID) REFERENCES Admin(UserID),
    CONSTRAINT fk_mt_comp FOREIGN KEY (complaintID) REFERENCES Complaint(complaintID)
);

-- 16. PhotoEvidence
CREATE TABLE PhotoEvidence (
    photoID INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    complaintID INT NOT NULL,
    fileData BLOB,
    fileFormat VARCHAR(50),
    fileSize BIGINT,
    fileName VARCHAR(255),
    PRIMARY KEY (photoID),
    CONSTRAINT fk_pe_comp FOREIGN KEY (complaintID) REFERENCES Complaint(complaintID) ON DELETE CASCADE
);

INSERT INTO "User" (email, password, fullName, phoneNumber, identityNumber) VALUES
('admin@tokba.com', 'admin1234', 'TokBa Admin', '+60123450001', '900101100001'),
('staff@tokba.com', 'staff1234', 'Ali Maintenance', '+60123450002', '920202100002'),
('camper@tokba.com', 'camper1234', 'Jamal Abdillah', '+60123456789', '051004141234');

INSERT INTO Admin (UserID, adminLevel) VALUES (1, 1);
INSERT INTO Staff (UserID, position) VALUES (2, 'Site Technician');
INSERT INTO Customer (UserID, address) VALUES (3, 'Shah Alam, Selangor');

INSERT INTO Accommodation (name, type, mapXPosition, mapYPosition, maxCapacity, pricePerNight, status) VALUES
('1', 'Plot', 33.0, 31.0, 4, 65.00, 'Active'),
('2', 'Plot', 28.0, 20.0, 4, 65.00, 'Active'),
('3', 'Plot', 37.0, 20.0, 4, 65.00, 'Active'),
('4', 'Plot', 54.0, 34.0, 4, 65.00, 'Active'),
('5', 'Plot', 53.0, 50.0, 4, 65.00, 'Active'),
('6', 'Plot', 59.0, 59.0, 4, 65.00, 'Active'),
('7', 'Plot', 68.0, 59.0, 4, 65.00, 'Active'),
('8', 'Plot', 58.0, 69.0, 4, 65.00, 'Active'),
('9', 'Plot', 66.0, 69.0, 4, 65.00, 'Active'),
('10', 'Plot', 77.0, 59.0, 4, 65.00, 'Active'),
('11', 'Plot', 74.0, 69.0, 4, 65.00, 'Active'),
('12', 'Plot', 82.0, 69.0, 4, 65.00, 'Active'),
('13', 'Plot', 77.0, 79.0, 4, 65.00, 'Active'),
('20', 'Plot', 37.0, 10.0, 4, 65.00, 'Active'),
('HALL 2', 'Hall', 67.0, 79.0, 15, 90.00, 'Active');

INSERT INTO Utility (name, fee, notes, status, maxQuantity) VALUES
('BBQ Pit Rental', 25.00, 'Includes grill net and 1 bag of charcoal', 'Active', 2),
('20m Power Extension Reel', 10.00, 'For tent basic lighting & phone charging', 'Active', 2),
('Extra Car Parking', 5.00, 'Additional vehicle beyond 1 car per tent', 'Active', 2);

INSERT INTO FAQ (category, questionKeyword, simulatedAnswerText) VALUES
('Pricing', 'price cost rate', 'Tent plots are RM65 (2D1N) or RM130 (3D2N) per tent. Hall 2 is RM90.'),
('Policies', 'pet dog cat', 'Yes, Tok''Ba Campsite is pet-friendly. Please keep pets under control.'),
('Parking', 'park car', 'Free parking is provided (1 tent includes 1 car; extra car is RM5).');

INSERT INTO Announcement (adminID, titleHeader, content, announcementType, status) VALUES
(1, 'Heavy Rain & River Safety Notice', 'Campers are advised to pitch tents away from the lower riverbank during heavy evening rain.', 'WEATHER FORECAST ALERT', 'Active'),
(1, 'Zone B Toilet Upgrade Completed', 'Our newly renovated shower and prayer room facilities near Zone B are now open 24 hours.', 'GENERAL INFO', 'Active');
