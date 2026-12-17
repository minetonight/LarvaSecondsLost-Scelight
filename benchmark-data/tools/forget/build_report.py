"""Builds the larva-leaks report page: inlines the analysis json (and the supply league tiers) into the template.

usage: python3 -I build_report.py <analysis json> <artifact html> <standalone html> [--bands <larva-supply-bands.properties>]

<artifact html>   page body for claude.ai Artifacts (no <html>/<head>; the host adds them)
<standalone html> the same page as a complete document to open in a browser
--bands           default: the module's band file in this repository
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.abspath(os.path.join(HERE, '..', '..', '..'))
DEFAULT_BANDS = os.path.join(REPO, 'LarvaSecondsLostExtMod', 'src', 'io', 'github', 'minetonight', 'larvasecondslostextmod', 'larva-supply-bands.properties')


def supply_bands(path):
    """@return [{'v': share, 'label': league}] of PREVENTIVE_OVERLORDS.ALL, weakest first"""
    for line in open(path, encoding='utf-8'):
        if line.startswith('PREVENTIVE_OVERLORDS.ALL='):
            return [{'v': int(v) / 1000.0, 'label': k} for k, v in (part.split(':') for part in line.strip().split('=', 1)[1].split(','))]
    return []


def main(argv):
    if len(argv) < 3:
        sys.exit(__doc__)
    data_path, art, standalone = argv[:3]
    bands = argv[argv.index('--bands') + 1] if '--bands' in argv else DEFAULT_BANDS
    data = json.load(open(data_path, encoding='utf-8'))
    data['supplyBands'] = supply_bands(bands) if os.path.exists(bands) else []
    template = open(os.path.join(HERE, 'report-template.html'), encoding='utf-8').read()
    page = template.replace('__DATA__', json.dumps(data, separators=(',', ':')).replace('</', '<\\/'))
    open(art, 'w', encoding='utf-8').write(page)
    head, rest = page.split('</style>', 1)
    open(standalone, 'w', encoding='utf-8').write(
        '<!doctype html><html lang="en"><head><meta charset="utf-8">'
        '<meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">'
        '<style>body{margin:0}[hidden]{display:none!important}</style>' + head + '</style></head><body>' + rest + '</body></html>')
    print('wrote', art, 'and', standalone)


if __name__ == '__main__':
    main(sys.argv[1:])
