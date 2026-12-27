-- V11: Align test_standard catalogue 100% with the AuraXL 2026 Brochure.
-- Safe additive migration: does not modify V1-V10 checksums or break existing request_standard references.

-- 1. Refine existing titles to match brochure wording & specifications
UPDATE test_standard
SET title = 'Radiated immunity: absorber-lined chamber, up to 300 V/m (Radar Bands)'
WHERE code = 'ISO 11452-2' AND category = 'RADIATED_IMMUNITY';

UPDATE test_standard
SET title = 'Conducted immunity: bulk current injection (BCI) up to 2.1 GHz'
WHERE code = 'ISO 11452-4' AND category = 'CONDUCTED_IMMUNITY';

UPDATE test_standard
SET title = 'Electrical transients: capacitive coupling clamp (CCC) for signal lines'
WHERE code = 'ISO 7637-3' AND category = 'TRANSIENTS';

UPDATE test_standard
SET title = 'Electrical transients: high-voltage systems (Pulse A & Pulse B)'
WHERE code = 'ISO 7637-4' AND category = 'TRANSIENTS';

UPDATE test_standard
SET title = 'Magnetic immunity up to 1 MHz'
WHERE code = 'MAGNETIC-IMMUNITY' AND category = 'ESD_MAGNETIC';

UPDATE test_standard
SET title = 'Vehicle EMC regulation — UN-ECE R10 Rev. 7'
WHERE code = 'UN-ECE R10' AND category = 'REGULATORY';

UPDATE test_standard
SET title = 'Automotive EMC regulation — AIS 004 (Part 3)'
WHERE code = 'AIS 004 (Part 3)' AND category = 'REGULATORY';

-- 2. Add missing standards & test capabilities from the AuraXL 2026 Brochure
INSERT INTO test_standard (code, title, category) VALUES
-- Radiated & Conducted Immunity / Stripline / Handheld & Human Exposure
('STRIPLINE',           'Component-level TEM cell and stripline EMC validation',         'RADIATED_IMMUNITY'),
('HANDHELD-TX',         'Handheld and portable transmitter testing (ISO & OEM methods)', 'RADIATED_IMMUNITY'),
('HUMAN-EXPOSURE',      'Human exposure testing (ISO & Global OEM methods)',             'ESD_MAGNETIC'),

-- High-Voltage (HV) & LV Electrical Validation (BOLAB Systems)
('LV 123',              'High-voltage electric vehicle component electrical testing',    'TRANSIENTS'),
('MBN LV 123',          'Mercedes-Benz HV electrical component validation',              'TRANSIENTS'),
('LV 124',              'Low-voltage electrical and electronic component testing',       'TRANSIENTS'),
('LV 148',              '48V electrical system component validation',                    'TRANSIENTS'),
('VW 80000',            'VW electrical and electronic component validation (up to 1000 V / 15 A)', 'TRANSIENTS'),
('VW 80300',            'VW high-voltage electric vehicle component testing',            'TRANSIENTS'),
('VW 80303',            'VW high-voltage electrical profile validation',                 'TRANSIENTS'),
('ISO 16750',           'Road vehicles — electrical loads & abnormal voltage testing',   'TRANSIENTS'),
('ISO 21498',           'Electrically propelled vehicles — HV voltage class B testing',  'TRANSIENTS'),
('VDA 320',             '48V electrical requirements for automotive components',         'TRANSIENTS'),
('PSA-HV-EV',           'PSA electric vehicle / HV waveform profile validation',         'TRANSIENTS'),
('HV-LV-ATTENUATION',   'High-voltage component EMC testing incl. HV-LV attenuation',    'CONDUCTED_EMISSIONS')
    ON CONFLICT (code, category) DO NOTHING;