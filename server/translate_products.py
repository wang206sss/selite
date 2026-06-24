import pymysql, urllib.request, urllib.parse, json, time

conn = pymysql.connect(host='127.0.0.1', port=3307, user='root', password='123456789',
                        database='instrument_db', charset='utf8mb4')
cur = conn.cursor()

# Get all products
cur.execute("SELECT id, name, brief_description, description, category FROM products")
products = cur.fetchall()
print(f"Found {len(products)} products")

def translate(text, target='en'):
    if not text or len(text.strip()) < 2:
        return text
    try:
        url = f"https://api.mymemory.translated.net/get?q={urllib.parse.quote(text)}&langpair=zh|{target}&de=rollins@rollinssax.com"
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
        with urllib.request.urlopen(req, timeout=8) as resp:
            data = json.loads(resp.read())
            t = data.get('responseData', {}).get('translatedText', '')
            if t and data.get('responseData', {}).get('match', 0) > 0:
                return t
    except Exception as e:
        print(f"  API error: {e}")
    return None

# Also translate category names
categories = set()
for p in products:
    if p[4]:
        categories.add(p[4])

cat_trans = {}
print(f"\nTranslating {len(categories)} categories...")
for cat in categories:
    t = translate(cat)
    if t:
        cat_trans[cat] = t
        print(f"  {cat} → {t}")
    time.sleep(0.3)

# Insert translations for each product
inserted = 0
for p in products:
    pid, name, brief, desc, cat = p
    print(f"\nProduct {pid}: {name[:30]}...")

    # English
    en_name = translate(name)
    en_brief = translate(brief) if brief else None
    en_cat = cat_trans.get(cat, cat)

    if en_name:
        cur.execute("""
            INSERT INTO product_i18n (product_id, lang_code, name, subtitle, brief, detail)
            VALUES (%s, 'en_US', %s, %s, %s, %s)
        """, (pid, en_name, None, en_brief, None))
        print(f"  en_US: {en_name[:50]}")
        inserted += 1

    # Japanese
    ja_name = translate(name, 'ja')
    ja_brief = translate(brief, 'ja') if brief else None
    if ja_name:
        cur.execute("""
            INSERT INTO product_i18n (product_id, lang_code, name, subtitle, brief, detail)
            VALUES (%s, 'ja_JP', %s, %s, %s, %s)
        """, (pid, ja_name, None, ja_brief, None))
        print(f"  ja_JP: {ja_name[:50]}")
        inserted += 1

    time.sleep(0.4)

conn.commit()
print(f"\nDone! {inserted} translations inserted for {len(products)} products")

# Verify
cur.execute("SELECT COUNT(*), lang_code FROM product_i18n GROUP BY lang_code")
for row in cur.fetchall():
    print(f"  {row[1]}: {row[0]} records")

conn.close()
