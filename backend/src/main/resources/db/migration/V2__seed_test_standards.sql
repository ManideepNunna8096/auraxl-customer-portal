-- Titles are short descriptive labels, not the official standard titles.
INSERT INTO test_standard (code, title, category) VALUES
                                                      ('CISPR 25',  'Conducted emissions: voltage and current',                  'CONDUCTED_EMISSIONS'),
                                                      ('CISPR 32',  'Conducted emissions: multimedia equipment',                 'CONDUCTED_EMISSIONS'),
                                                      ('EN 55032',  'Conducted emissions: multimedia equipment',                 'CONDUCTED_EMISSIONS'),

                                                      ('CISPR 25',  'Radiated emissions: antenna, stripline and TEM cell',       'RADIATED_EMISSIONS'),
                                                      ('CISPR 12',  'Radiated emissions: vehicles',                              'RADIATED_EMISSIONS'),
                                                      ('AIS 004 (Part 3)', 'Radiated emissions',                                 'RADIATED_EMISSIONS'),

                                                      ('ISO 11452-2',  'Radiated immunity: absorber-lined chamber',              'RADIATED_IMMUNITY'),
                                                      ('ISO 11452-3',  'Radiated immunity: TEM cell',                            'RADIATED_IMMUNITY'),
                                                      ('ISO 11452-11', 'Radiated immunity: reverberation chamber',               'RADIATED_IMMUNITY'),
                                                      ('IEC 61000-4-3','Radiated RF electromagnetic field immunity',             'RADIATED_IMMUNITY'),

                                                      ('ISO 11452-4',  'Conducted immunity: bulk current injection (BCI)',       'CONDUCTED_IMMUNITY'),
                                                      ('IEC 61000-4-6','Conducted immunity: RF-induced disturbances',            'CONDUCTED_IMMUNITY'),

                                                      ('ISO 7637-2', 'Electrical transients: conduction along supply lines',     'TRANSIENTS'),
                                                      ('ISO 7637-3', 'Electrical transients: coupling via non-supply lines',     'TRANSIENTS'),
                                                      ('ISO 7637-4', 'Electrical transients: high-voltage systems',              'TRANSIENTS'),

                                                      ('ISO 10605',         'Electrostatic discharge (ESD)',                     'ESD_MAGNETIC'),
                                                      ('IEC 61000-4-2',     'Electrostatic discharge (ESD) immunity',            'ESD_MAGNETIC'),
                                                      ('MAGNETIC-EMISSION', 'Magnetic emission measurement',                     'ESD_MAGNETIC'),
                                                      ('MAGNETIC-IMMUNITY', 'Magnetic immunity',                                 'ESD_MAGNETIC'),

                                                      ('UN-ECE R10',        'Vehicle electromagnetic compatibility regulation',  'REGULATORY'),
                                                      ('AIS 004 (Part 3)',  'Automotive EMC regulation',                         'REGULATORY'),
                                                      ('OEM-SPECIFIC',      'Global OEM-specific specification',                 'REGULATORY');