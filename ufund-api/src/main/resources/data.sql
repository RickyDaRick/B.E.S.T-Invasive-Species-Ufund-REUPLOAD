INSERT INTO app_user (user_name, password, is_manager)
VALUES
    ('Admin', '4321', TRUE),
    ('Funder', '1234', FALSE)
ON CONFLICT (user_name) DO NOTHING;

INSERT INTO needs (
    name, description, goal, current_amount, location,
    start_date, end_date, type, hidden, proposed
)
SELECT v.name, v.description, v.goal, v.current_amount, v.location,
       v.start_date, v.end_date, v.type, v.hidden, v.proposed
FROM (VALUES
    ('Work Gloves and Trash Bags',
     'Gloves and heavy-duty bags for volunteers removing invasive plants.',
     300.0, 0.0, 'Rochester, NY', NULL::date, NULL::date, 0, FALSE, FALSE),

    ('Hand Tools for Weed Removal',
     'Shovels, trowels, and loppers for pulling invasive plants.',
     500.0, 0.0, 'Buffalo, NY', NULL::date, NULL::date, 0, FALSE, FALSE),

    ('Trailhead Boot Brushes',
     'Boot brush stations so hikers can clean off seeds before entering a trail.',
     400.0, 0.0, 'Ithaca, NY', NULL::date, NULL::date, 0, FALSE, FALSE),

    ('Native Plant Seedlings',
     'Native trees and shrubs to replant areas where invasive plants were removed.',
     800.0, 0.0, 'Syracuse, NY', NULL::date, NULL::date, 0, FALSE, FALSE),

    ('Identification Signs',
     'Signs that show what common invasive plants look like and how to report them.',
     350.0, 0.0, 'Albany, NY', NULL::date, NULL::date, 0, FALSE, FALSE),

    ('Spring Park Cleanup Day',
     'A volunteer day to pull invasive plants and clear brush at a local park.',
     400.0, 0.0, 'Rochester, NY', DATE '2027-04-24', DATE '2027-04-24', 1, FALSE, FALSE),

    ('Summer Creek Cleanup',
     'A weekend event to remove invasive plants from a creek bank.',
     450.0, 0.0, 'Utica, NY', DATE '2027-07-10', DATE '2027-07-11', 1, FALSE, FALSE),

    ('Volunteer Training Day',
     'A workshop teaching volunteers how to identify and safely remove invasive plants.',
     300.0, 0.0, 'Binghamton, NY', DATE '2027-03-20', DATE '2027-03-20', 1, FALSE, FALSE),

    ('Fall Tree Planting Event',
     'A community planting day to add native trees where invasives were cleared.',
     700.0, 0.0, 'Saratoga Springs, NY', DATE '2027-10-02', DATE '2027-10-02', 1, FALSE, FALSE),

    ('School Awareness Week',
     'Posters, handouts, and activities to teach students about invasive species.',
     250.0, 0.0, 'Watertown, NY', DATE '2027-04-19', DATE '2027-04-23', 1, FALSE, FALSE),

    ('Monthly Volunteer Cleanups',
     'Supplies and snacks for a recurring monthly cleanup group.',
     1000.0, 0.0, 'Rochester, NY', DATE '2027-01-01', NULL::date, 2, FALSE, FALSE),

    ('Native Plant Garden Upkeep',
     'Ongoing watering, mulch, and tools to maintain a native plant garden.',
     900.0, 0.0, 'Ithaca, NY', DATE '2027-01-01', NULL::date, 2, FALSE, FALSE),

    ('Trail Maintenance Fund',
     'Regular trail care to keep invasive plants from spreading along paths.',
     1200.0, 0.0, 'Oswego, NY', DATE '2027-01-01', NULL::date, 2, FALSE, FALSE),

    ('Invasive Species Hotline',
     'Phone and web tools for residents to report sightings and get advice.',
     800.0, 0.0, 'Albany, NY', DATE '2027-01-01', NULL::date, 2, FALSE, FALSE),

    ('Youth Conservation Club',
     'Supplies for a recurring after-school club that learns about local plants and wildlife.',
     1100.0, 0.0, 'Syracuse, NY', DATE '2027-01-01', NULL::date, 2, FALSE, FALSE)
) AS v(name, description, goal, current_amount, location,
       start_date, end_date, type, hidden, proposed)
WHERE NOT EXISTS (
    SELECT 1 FROM needs n WHERE n.name = v.name
);