-- Seed data for The Internet Airline

-- Insert 50 Cities
INSERT INTO
    City (cityid, title, state)
VALUES (1, 'Seattle', 'WA'),
    (2, 'Los Angeles', 'CA'),
    (3, 'Portland', 'OR'),
    (4, 'Boise', 'ID'),
    (5, 'Las Vegas', 'NV'),
    (6, 'Phoenix', 'AZ'),
    (7, 'Salt Lake City', 'UT'),
    (8, 'Albuquerque', 'NM'),
    (9, 'Denver', 'CO'),
    (10, 'Cheyenne', 'WY'),
    (11, 'Dallas', 'TX'),
    (12, 'Oklahoma City', 'OK'),
    (13, 'Lincoln', 'NE'),
    (14, 'Pierre', 'SD'),
    (15, 'Bismarck', 'ND'),
    (16, 'St. Paul', 'MN'),
    (17, 'Des Moines', 'IA'),
    (18, 'Jefferson City', 'MO'),
    (19, 'Little Rock', 'AR'),
    (20, 'Topeka', 'KS'),
    (21, 'Baton Rouge', 'LA'),
    (22, 'Juneau', 'AK'),
    (23, 'Hartford', 'CT'),
    (24, 'Dover', 'DE'),
    (25, 'Tallahassee', 'FL'),
    (26, 'Atlanta', 'GA'),
    (27, 'Honolulu', 'HI'),
    (28, 'Chicago', 'IL'),
    (29, 'Indianapolis', 'IN'),
    (30, 'Frankfort', 'KY'),
    (31, 'Augusta', 'ME'),
    (32, 'Montgomery', 'AL'),
    (33, 'Baltimore', 'MD'),
    (34, 'Boston', 'MA'),
    (35, 'Lansing', 'MI'),
    (36, 'Jackson', 'MS'),
    (37, 'Helena', 'MT'),
    (38, 'Concord', 'NH'),
    (39, 'Trenton', 'NJ'),
    (40, 'Albany', 'NY'),
    (41, 'Raleigh', 'NC'),
    (42, 'Columbus', 'OH'),
    (43, 'Harrisburg', 'PA'),
    (44, 'Providence', 'RI'),
    (45, 'Columbia', 'SC'),
    (46, 'Montpelier', 'VT'),
    (47, 'Richmond', 'VA'),
    (48, 'Charleston', 'WV'),
    (49, 'Madison', 'WI'),
    (50, 'Nashville', 'TN');

-- Insert Sample Customers for Testing
INSERT INTO
    Customer (
        cid,
        cname,
        email,
        address,
        password
    )
VALUES (
        1,
        'Alice Smith',
        'alice@airline.com',
        '123 Pine St, Seattle, WA 98101',
        'password123'
    ),
    (
        2,
        'Bob Johnson',
        'bob@airline.com',
        '456 Oak Ave, Los Angeles, CA 90001',
        'securepass'
    ),
    (
        3,
        'Charlie Brown',
        'charlie@airline.com',
        '789 Broadway, New York, NY 10001',
        'mypassword'
    );

-- Insert Base Flights (Class: 1=First, 2=Business, 3=Economy)
-- Flights for Today (CURDATE())
INSERT INTO
    Flight (
        fid,
        fnumber,
        fdate,
        ftime,
        price,
        class,
        capacity,
        available,
        orig,
        dest
    )
VALUES
    -- Seattle (1) <-> Los Angeles (2)
    (
        1,
        101,
        CURDATE(),
        '08:30:00',
        189.00,
        3,
        150,
        150,
        1,
        2
    ),
    (
        2,
        102,
        CURDATE(),
        '13:00:00',
        219.00,
        2,
        120,
        120,
        1,
        2
    ),
    (
        3,
        103,
        CURDATE(),
        '17:45:00',
        169.00,
        3,
        150,
        150,
        1,
        2
    ),
    (
        4,
        201,
        CURDATE(),
        '09:15:00',
        189.00,
        3,
        150,
        150,
        2,
        1
    ),
    (
        5,
        202,
        CURDATE(),
        '14:30:00',
        225.00,
        2,
        120,
        120,
        2,
        1
    ),
    (
        6,
        203,
        CURDATE(),
        '19:00:00',
        175.00,
        3,
        150,
        150,
        2,
        1
    ),

-- Seattle (1) <-> Portland (3)
(
    7,
    301,
    CURDATE(),
    '07:30:00',
    89.00,
    3,
    100,
    100,
    1,
    3
),
(
    8,
    302,
    CURDATE(),
    '16:00:00',
    95.00,
    3,
    100,
    100,
    1,
    3
),
(
    9,
    303,
    CURDATE(),
    '11:00:00',
    89.00,
    3,
    100,
    100,
    3,
    1
),
(
    10,
    304,
    CURDATE(),
    '18:30:00',
    99.00,
    3,
    100,
    100,
    3,
    1
),

-- Los Angeles (2) <-> Las Vegas (5)
(
    11,
    401,
    CURDATE(),
    '10:00:00',
    119.00,
    3,
    180,
    180,
    2,
    5
),
(
    12,
    402,
    CURDATE(),
    '15:20:00',
    145.00,
    2,
    140,
    140,
    2,
    5
),
(
    13,
    501,
    CURDATE(),
    '12:45:00',
    119.00,
    3,
    180,
    180,
    5,
    2
),
(
    14,
    502,
    CURDATE(),
    '20:15:00',
    129.00,
    3,
    180,
    180,
    5,
    2
),

-- Denver (9) <-> Dallas (11)
(
    15,
    601,
    CURDATE(),
    '08:45:00',
    199.00,
    3,
    160,
    160,
    9,
    11
),
(
    16,
    602,
    CURDATE(),
    '16:30:00',
    205.00,
    3,
    160,
    160,
    11,
    9
),

-- Boston (34) <-> Albany (40)
(
    17,
    701,
    CURDATE(),
    '09:00:00',
    149.00,
    3,
    120,
    120,
    34,
    40
),
(
    18,
    702,
    CURDATE(),
    '17:00:00',
    149.00,
    3,
    120,
    120,
    40,
    34
),

-- Atlanta (26) <-> Nashville (50)
(
    19,
    801,
    CURDATE(),
    '08:00:00',
    129.00,
    3,
    130,
    130,
    26,
    50
),
(
    20,
    802,
    CURDATE(),
    '15:45:00',
    135.00,
    3,
    130,
    130,
    50,
    26
),

-- Seattle -> LA with only 2 seats
( 21, 999, CURDATE(), '22:00:00', 299.00, 1, 10, 2, 1, 2 );

-- Flights for Tomorrow (TIMESTAMPADD(DAY, 1, CURDATE()))
INSERT INTO
    Flight (
        fid,
        fnumber,
        fdate,
        ftime,
        price,
        class,
        capacity,
        available,
        orig,
        dest
    )
VALUES (
        22,
        101,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '08:30:00',
        189.00,
        3,
        150,
        150,
        1,
        2
    ),
    (
        23,
        102,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '13:00:00',
        219.00,
        2,
        120,
        120,
        1,
        2
    ),
    (
        24,
        201,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '09:15:00',
        189.00,
        3,
        150,
        150,
        2,
        1
    ),
    (
        25,
        202,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '14:30:00',
        225.00,
        2,
        120,
        120,
        2,
        1
    ),
    (
        26,
        301,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '07:30:00',
        89.00,
        3,
        100,
        100,
        1,
        3
    ),
    (
        27,
        303,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '11:00:00',
        89.00,
        3,
        100,
        100,
        3,
        1
    ),
    (
        28,
        401,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '10:00:00',
        119.00,
        3,
        180,
        180,
        2,
        5
    ),
    (
        29,
        501,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '12:45:00',
        119.00,
        3,
        180,
        180,
        5,
        2
    ),
    (
        30,
        601,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '08:45:00',
        199.00,
        3,
        160,
        160,
        9,
        11
    ),
    (
        31,
        602,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '16:30:00',
        205.00,
        3,
        160,
        160,
        11,
        9
    );

-- Flights for Day 2 to Day 7 for testing
INSERT INTO
    Flight (
        fid,
        fnumber,
        fdate,
        ftime,
        price,
        class,
        capacity,
        available,
        orig,
        dest
    )
VALUES (
        32,
        101,
        TIMESTAMPADD(DAY, 2, CURDATE()),
        '08:30:00',
        189.00,
        3,
        150,
        150,
        1,
        2
    ),
    (
        33,
        201,
        TIMESTAMPADD(DAY, 2, CURDATE()),
        '09:15:00',
        189.00,
        3,
        150,
        150,
        2,
        1
    ),
    (
        34,
        101,
        TIMESTAMPADD(DAY, 3, CURDATE()),
        '08:30:00',
        189.00,
        3,
        150,
        150,
        1,
        2
    ),
    (
        35,
        201,
        TIMESTAMPADD(DAY, 3, CURDATE()),
        '09:15:00',
        189.00,
        3,
        150,
        150,
        2,
        1
    ),
    (
        36,
        101,
        TIMESTAMPADD(DAY, 7, CURDATE()),
        '08:30:00',
        189.00,
        3,
        150,
        150,
        1,
        2
    ),
    (
        37,
        201,
        TIMESTAMPADD(DAY, 7, CURDATE()),
        '09:15:00',
        189.00,
        3,
        150,
        150,
        2,
        1
    ),
    (
        38,
        401,
        TIMESTAMPADD(DAY, 7, CURDATE()),
        '10:00:00',
        119.00,
        3,
        180,
        180,
        2,
        5
    ),
    (
        39,
        501,
        TIMESTAMPADD(DAY, 7, CURDATE()),
        '12:45:00',
        119.00,
        3,
        180,
        180,
        5,
        2
    );

-- Flights for Today Between 5 busiest airports: ATL (26), DFW/Dallas (11), ORD/Chicago (28), DEN (9), LAX (2)
INSERT INTO
    Flight (
        fid,
        fnumber,
        fdate,
        ftime,
        price,
        class,
        capacity,
        available,
        orig,
        dest
    )
VALUES
    -- Atlanta (26) <-> Dallas (11)
    (
        40,
        1001,
        CURDATE(),
        '08:00:00',
        159.00,
        3,
        160,
        160,
        26,
        11
    ),
    (
        41,
        1002,
        CURDATE(),
        '12:30:00',
        165.00,
        3,
        160,
        160,
        11,
        26
    ),
    -- Atlanta (26) <-> Chicago (28)
    (
        42,
        1003,
        CURDATE(),
        '08:30:00',
        149.00,
        3,
        160,
        160,
        26,
        28
    ),
    (
        43,
        1004,
        CURDATE(),
        '13:15:00',
        155.00,
        3,
        160,
        160,
        28,
        26
    ),
    -- Atlanta (26) <-> Denver (9)
    (
        44,
        1005,
        CURDATE(),
        '09:00:00',
        199.00,
        3,
        150,
        150,
        26,
        9
    ),
    (
        45,
        1006,
        CURDATE(),
        '14:00:00',
        209.00,
        2,
        140,
        140,
        9,
        26
    ),
    -- Atlanta (26) <-> Los Angeles (2)
    (
        46,
        1007,
        CURDATE(),
        '09:30:00',
        249.00,
        3,
        180,
        180,
        26,
        2
    ),
    (
        47,
        1008,
        CURDATE(),
        '15:00:00',
        259.00,
        2,
        160,
        160,
        2,
        26
    ),
    -- Dallas (11) <-> Chicago (28)
    (
        48,
        1009,
        CURDATE(),
        '10:00:00',
        139.00,
        3,
        160,
        160,
        11,
        28
    ),
    (
        49,
        1010,
        CURDATE(),
        '15:30:00',
        145.00,
        3,
        160,
        160,
        28,
        11
    ),
    -- Dallas (11) <-> Denver (9)
    (
        50,
        1011,
        CURDATE(),
        '10:30:00',
        139.00,
        3,
        150,
        150,
        11,
        9
    ),
    (
        51,
        1012,
        CURDATE(),
        '16:00:00',
        149.00,
        3,
        150,
        150,
        9,
        11
    ),
    -- Dallas (11) <-> Los Angeles (2)
    (
        52,
        1013,
        CURDATE(),
        '11:00:00',
        189.00,
        3,
        180,
        180,
        11,
        2
    ),
    (
        53,
        1014,
        CURDATE(),
        '16:45:00',
        195.00,
        2,
        160,
        160,
        2,
        11
    ),
    -- Chicago (28) <-> Denver (9)
    (
        54,
        1015,
        CURDATE(),
        '11:15:00',
        149.00,
        3,
        160,
        160,
        28,
        9
    ),
    (
        55,
        1016,
        CURDATE(),
        '17:00:00',
        155.00,
        3,
        160,
        160,
        9,
        28
    ),
    -- Chicago (28) <-> Los Angeles (2)
    (
        56,
        1017,
        CURDATE(),
        '11:45:00',
        219.00,
        3,
        180,
        180,
        28,
        2
    ),
    (
        57,
        1018,
        CURDATE(),
        '17:30:00',
        229.00,
        2,
        160,
        160,
        2,
        28
    ),
    -- Denver (9) <-> Los Angeles (2)
    (
        58,
        1019,
        CURDATE(),
        '12:00:00',
        159.00,
        3,
        160,
        160,
        9,
        2
    ),
    (
        59,
        1020,
        CURDATE(),
        '18:15:00',
        169.00,
        3,
        160,
        160,
        2,
        9
    );

-- Flights for Tomorrow between 5 busiest: ATL (26), DFW/Dallas (11), ORD/Chicago (28), DEN (9), LAX (2)
INSERT INTO
    Flight (
        fid,
        fnumber,
        fdate,
        ftime,
        price,
        class,
        capacity,
        available,
        orig,
        dest
    )
VALUES
    -- Atlanta (26) <-> Dallas (11)
    (
        60,
        1001,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '08:00:00',
        159.00,
        3,
        160,
        160,
        26,
        11
    ),
    (
        61,
        1002,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '12:30:00',
        165.00,
        3,
        160,
        160,
        11,
        26
    ),
    -- Atlanta (26) <-> Chicago (28)
    (
        62,
        1003,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '08:30:00',
        149.00,
        3,
        160,
        160,
        26,
        28
    ),
    (
        63,
        1004,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '13:15:00',
        155.00,
        3,
        160,
        160,
        28,
        26
    ),
    -- Atlanta (26) <-> Denver (9)
    (
        64,
        1005,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '09:00:00',
        199.00,
        3,
        150,
        150,
        26,
        9
    ),
    (
        65,
        1006,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '14:00:00',
        209.00,
        2,
        140,
        140,
        9,
        26
    ),
    -- Atlanta (26) <-> Los Angeles (2)
    (
        66,
        1007,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '09:30:00',
        249.00,
        3,
        180,
        180,
        26,
        2
    ),
    (
        67,
        1008,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '15:00:00',
        259.00,
        2,
        160,
        160,
        2,
        26
    ),
    -- Dallas (11) <-> Chicago (28)
    (
        68,
        1009,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '10:00:00',
        139.00,
        3,
        160,
        160,
        11,
        28
    ),
    (
        69,
        1010,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '15:30:00',
        145.00,
        3,
        160,
        160,
        28,
        11
    ),
    -- Dallas (11) <-> Denver (9)
    (
        70,
        1011,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '10:30:00',
        139.00,
        3,
        150,
        150,
        11,
        9
    ),
    (
        71,
        1012,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '16:00:00',
        149.00,
        3,
        150,
        150,
        9,
        11
    ),
    -- Dallas (11) <-> Los Angeles (2)
    (
        72,
        1013,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '11:00:00',
        189.00,
        3,
        180,
        180,
        11,
        2
    ),
    (
        73,
        1014,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '16:45:00',
        195.00,
        2,
        160,
        160,
        2,
        11
    ),
    -- Chicago (28) <-> Denver (9)
    (
        74,
        1015,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '11:15:00',
        149.00,
        3,
        160,
        160,
        28,
        9
    ),
    (
        75,
        1016,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '17:00:00',
        155.00,
        3,
        160,
        160,
        9,
        28
    ),
    -- Chicago (28) <-> Los Angeles (2)
    (
        76,
        1017,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '11:45:00',
        219.00,
        3,
        180,
        180,
        28,
        2
    ),
    (
        77,
        1018,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '17:30:00',
        229.00,
        2,
        160,
        160,
        2,
        28
    ),
    -- Denver (9) <-> Los Angeles (2)
    (
        78,
        1019,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '12:00:00',
        159.00,
        3,
        160,
        160,
        9,
        2
    ),
    (
        79,
        1020,
        TIMESTAMPADD(DAY, 1, CURDATE()),
        '18:15:00',
        169.00,
        3,
        160,
        160,
        2,
        9
    );