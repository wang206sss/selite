"""
批量处理全站残留中文：
1. 扫描所有模板中未 i18n 化的中文文本
2. 自动生成 key → MyMemory API 翻译 10 语种
3. 更新模板 + 所有 properties 文件
跑完后你只需检查翻译质量，不对的手动改一下就行。
"""
import os, re, hashlib, urllib.request, urllib.parse, json, time, sys

TEMPLATE_DIR = 'src/main/resources/templates'
I18N_DIR = 'src/main/resources/i18n'
SKIP_PATTERNS = [r'<script', r'<style', r'<!--', r'th:text=', r'#\{']

def contains_chinese(s):
    return bool(re.search(r'[一-鿿]', s))

def make_key(text):
    """从中文文本生成唯一 key"""
    h = hashlib.md5(text.encode()).hexdigest()[:8]
    return f'auto.{h}'

def translate(text, target='en'):
    if not text or len(text.strip()) < 2: return text
    try:
        url = f"https://api.mymemory.translated.net/get?q={urllib.parse.quote(text)}&langpair=zh|{target}&de=rollins@rollinssax.com"
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
        with urllib.request.urlopen(req, timeout=5) as resp:
            data = json.loads(resp.read())
            t = data.get('responseData', {}).get('translatedText', '')
            if t and data.get('responseData', {}).get('match', 0) > 0:
                return t
    except: pass
    return None

# Lang codes for API
API_CODES = {'en_US':'en','ja_JP':'ja','ko_KR':'ko','fr_FR':'fr','de_DE':'de','es_ES':'es','pt_PT':'pt','it_IT':'it','ru_RU':'ru'}

print('=== Step 1: Scanning templates for Chinese text ===')
replacements = {}  # {text: key}

for root, dirs, files in os.walk(TEMPLATE_DIR):
    for f in files:
        if not f.endswith('.html'): continue
        path = os.path.join(root, f)
        with open(path, 'r', encoding='utf-8') as fh:
            content = fh.read()

        # Find text between > and < that contains Chinese
        for m in re.finditer(r'>([^<>]*[一-鿿][^<>]*)<', content):
            txt = m.group(1).strip()
            if not txt or len(txt) < 2: continue
            # Skip already i18n-ized
            before = content[max(0,m.start()-100):m.start()]
            if 'th:text=' in before or '#{' in before: continue
            if txt not in replacements:
                replacements[txt] = make_key(txt)

print(f'Found {len(replacements)} unique Chinese texts to translate')

# Load existing keys
zh = {}
with open(f'{I18N_DIR}/messages_zh_CN.properties', 'r', encoding='utf-8') as f:
    for line in f:
        line = line.strip()
        if line and not line.startswith('#') and '=' in line:
            k, v = line.split('=', 1); zh[k] = v

# Filter out texts already in existing keys
existing_values = set(zh.values())
new = {k: v for k, v in replacements.items() if v not in zh and k not in existing_values}
print(f'New keys to add: {len(new)} (already covered: {len(replacements)-len(new)})')

if not new:
    print('Nothing new to translate!')
    sys.exit(0)

# Add to zh_CN
for text, key in new.items():
    zh[key] = text
with open(f'{I18N_DIR}/messages_zh_CN.properties', 'w', encoding='utf-8') as f:
    f.write('# ROLLINS - zh_CN\n')
    for k, v in sorted(zh.items()): f.write(f'{k}={v}\n')
import shutil; shutil.copy(f'{I18N_DIR}/messages_zh_CN.properties', f'{I18N_DIR}/messages.properties')
print(f'zh_CN: {len(zh)} keys')

# Translate to 9 languages
print(f'\n=== Step 2: Translating to 9 languages (this may take a few minutes) ===')
for lang_code, api_code in API_CODES.items():
    fname = f'{I18N_DIR}/messages_{lang_code}.properties'
    data = {}
    with open(fname, 'r', encoding='utf-8') as f:
        for line in f:
            line = line.strip()
            if line and not line.startswith('#') and '=' in line:
                k, v = line.split('=', 1); data[k] = v

    added = 0
    for text, key in new.items():
        if key in data: continue
        translated = translate(text, api_code)
        if translated:
            data[key] = translated
            added += 1
        else:
            data[key] = text  # Fallback to Chinese
        time.sleep(0.15)  # Rate limit

    with open(fname, 'w', encoding='utf-8') as f:
        f.write(f'# ROLLINS - {lang_code}\n')
        for k, v in sorted(data.items()): f.write(f'{k}={v}\n')
    print(f'  {lang_code}: {len(data)} keys ({added} new translated)')

# Update templates
print(f'\n=== Step 3: Updating templates ===')
for root, dirs, files in os.walk(TEMPLATE_DIR):
    for f in files:
        if not f.endswith('.html'): continue
        path = os.path.join(root, f)
        with open(path, 'r', encoding='utf-8') as fh:
            content = fh.read()
        modified = False
        for text, key in new.items():
            # Only replace if not already wrapped in th:text
            old = f'>{text}<'
            new_html = f' th:text="#{{{key}}}">{text}<'
            if old in content and f'th:text="#{{{key}}}"' not in content:
                # Check this exact occurrence isn't inside a script/style tag
                idx = content.find(old)
                before = content[max(0,idx-200):idx]
                if '<script' not in before[-50:] and '<style' not in before[-50:]:
                    content = content.replace(old, new_html, 1)
                    modified = True
        if modified:
            with open(path, 'w', encoding='utf-8') as fh:
                fh.write(content)
            rel = os.path.relpath(path, TEMPLATE_DIR)
            print(f'  Updated: {rel}')

print('\n=== Done! ===')
print(f'Added {len(new)} new keys translated to 10 languages')
print('Run: cp -r src/main/resources/i18n target/classes/ && cp -r src/main/resources/templates target/classes/')
print('Then refresh the page to see changes.')
print('Review machine translations in src/main/resources/i18n/messages_en_US.properties')
