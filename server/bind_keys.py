"""
安全版：绑定已有 i18n key 到模板中文文本。
先挖掉 <script> 和 <style> 块再扫描，绝不影响 JS/CSS 代码。
"""
import os, re

TPL = 'src/main/resources/templates'
I18N = 'src/main/resources/i18n'

# 1. 加载 zh_CN → {value: key}
val2key = {}
with open(f'{I18N}/messages_zh_CN.properties', 'r', encoding='utf-8') as f:
    for line in f:
        line = line.strip()
        if line and not line.startswith('#') and '=' in line:
            k, v = line.split('=', 1)
            val2key[v.strip()] = k
print(f'Loaded {len(val2key)} keys from zh_CN')

# 2. 扫描每个模板
updated = 0
for root, dirs, files in os.walk(TPL):
    if '/admin' in root or '/auth' in root: continue
    for fn in files:
        if not fn.endswith('.html'): continue
        path = os.path.join(root, fn)
        with open(path, 'r', encoding='utf-8') as fh:
            original = fh.read()

        # 挖掉 <script> 和 <style> 块，换成等长空格
        safe = original
        safe = re.sub(r'<script[^>]*>.*?</script>',
                      lambda m: ' ' * len(m.group()), safe, flags=re.S)
        safe = re.sub(r'<style[^>]*>.*?</style>',
                      lambda m: ' ' * len(m.group()), safe, flags=re.S)

        modified = False
        content = original

        # 找 safe 中的中文文本
        for m in re.finditer(r'>([^<>]*[一-鿿][^<>]*)<', safe):
            txt = m.group(1).strip()
            if len(txt) < 2: continue

            key = val2key.get(txt)
            if not key: continue

            old = f'>{txt}<'
            new = f' th:text="#{{{key}}}">{txt}<'

            # 只在 original 中替换，且仅当该位置还没 th:text
            idx = content.find(old)
            if idx < 0: continue
            before = content[max(0, idx-200):idx]
            if 'th:text=' in before[-80:]: continue
            if '<script' in before[-80:]: continue
            if '<style' in before[-80:]: continue

            content = content.replace(old, new, 1)
            modified = True

        if modified:
            with open(path, 'w', encoding='utf-8') as fh:
                fh.write(content)
            rel = os.path.relpath(path, TPL)
            print(f'  {rel}')
            updated += 1

print(f'\nUpdated {updated} files.')
print('Sync: cp -r src/main/resources/templates target/classes/')
