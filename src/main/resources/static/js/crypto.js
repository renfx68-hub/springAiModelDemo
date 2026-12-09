const $ = (selector, root = document) => root.querySelector(selector);

const TOKEN_KEY = 'latiao-token';

function toast(message) {
  const region = $('#toastRegion');
  if (!region) return;
  const element = document.createElement('div');
  element.className = 'toast';
  element.textContent = message;
  region.append(element);
  window.setTimeout(() => element.remove(), 4200);
}

async function api(path, body = {}) {
  const headers = { 'Content-Type': 'application/json' };
  try {
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) headers.Authorization = `Bearer ${token}`;
  } catch { /* 隐私模式下忽略 */ }
  let response;
  try {
    response = await fetch(path, { method: 'POST', headers, body: JSON.stringify(body) });
  } catch {
    throw new Error('网络异常，请确认服务已启动');
  }
  let data = null;
  try { data = await response.json(); } catch { /* 非 JSON 响应 */ }
  if (!response.ok) {
    if (response.status === 401) throw new Error('请先回到聊天页登录后再使用');
    throw new Error(data?.message || `请求失败（HTTP ${response.status}）`);
  }
  return data;
}

function setStatus(element, message, kind = '') {
  if (!element) return;
  element.textContent = message || '';
  element.className = 'lab-status' + (kind ? ` ${kind}` : '');
}

async function withBusy(button, task) {
  if (!button) return task();
  const original = button.textContent;
  button.disabled = true;
  button.textContent = '计算中…';
  try {
    return await task();
  } finally {
    button.disabled = false;
    button.textContent = original;
  }
}

/* ---------- 主题与高亮 ---------- */

const themeToggle = $('#themeToggle');

function syncThemeIcon() {
  if (!themeToggle) return;
  const light = document.documentElement.dataset.theme === 'light';
  themeToggle.textContent = light ? '☀️' : '🌙';
  themeToggle.title = light ? '切换到夜间主题' : '切换到白天主题';
}

themeToggle?.addEventListener('click', () => {
  const next = document.documentElement.dataset.theme === 'light' ? 'dark' : 'light';
  document.documentElement.dataset.theme = next;
  try { localStorage.setItem('latiao-theme', next); } catch { /* 忽略存储失败 */ }
  syncThemeIcon();
});

syncThemeIcon();
if (window.hljs) window.hljs.highlightAll();

/* ---------- 02 编码 ---------- */

const textEncoder = new TextEncoder();

function bytesToBase64(bytes) {
  let binary = '';
  for (const byte of bytes) binary += String.fromCharCode(byte);
  return btoa(binary);
}

function base64ToBytes(text) {
  const binary = atob(text.replace(/\s/g, ''));
  return Uint8Array.from(binary, (char) => char.charCodeAt(0));
}

function bytesToHex(bytes) {
  return Array.from(bytes, (byte) => byte.toString(16).padStart(2, '0')).join('');
}

function hexToBytes(text) {
  const clean = text.replace(/\s/g, '');
  if (clean.length % 2 !== 0 || !/^[0-9a-fA-F]*$/.test(clean)) throw new Error('不是合法的十六进制');
  const bytes = new Uint8Array(clean.length / 2);
  for (let i = 0; i < bytes.length; i += 1) bytes[i] = parseInt(clean.slice(i * 2, i * 2 + 2), 16);
  return bytes;
}

function runEncode(decode) {
  const input = $('#encInput').value;
  const format = $('#encFormat').value;
  const status = $('#encStatus');
  try {
    if (!decode) {
      const bytes = textEncoder.encode(input);
      $('#encOutput').value = format === 'BASE64' ? bytesToBase64(bytes) : bytesToHex(bytes);
      setStatus(status, '编码完成：这只是换了一种表示方式，没有任何密钥保护。', 'ok');
    } else {
      const bytes = format === 'BASE64' ? base64ToBytes(input) : hexToBytes(input);
      $('#encOutput').value = new TextDecoder('utf-8', { fatal: true }).decode(bytes);
      setStatus(status, '解码完成：任何人都能对编码内容做同样的操作。', 'ok');
    }
  } catch {
    setStatus(status, `❌ 解码失败：输入不是合法的 ${format}，或不是 UTF-8 文本`, 'error');
  }
}

$('#encEncode')?.addEventListener('click', () => runEncode(false));
$('#encDecode')?.addEventListener('click', () => runEncode(true));

/* ---------- 03 哈希 ---------- */

const hashAlgorithm = $('#hashAlgorithm');

function syncHashKeyField() {
  const keyField = $('#hashKeyField');
  if (keyField) keyField.hidden = hashAlgorithm.value !== 'HMAC-SHA256';
}

hashAlgorithm?.addEventListener('change', syncHashKeyField);
syncHashKeyField();

$('#hashRun')?.addEventListener('click', () => withBusy($('#hashRun'), async () => {
  const status = $('#hashStatus');
  const text = $('#hashText').value;
  const algorithm = hashAlgorithm.value;
  const key = $('#hashKey')?.value || '';
  try {
    const first = await api('/api/crypto/hash', { text, algorithm, key });
    const second = await api('/api/crypto/hash', { text: `${text} `, algorithm, key });
    $('#hashDigest').value = first.digestHex;
    $('#hashDigest2').value = second.digestHex;
    $('#hashBits').textContent = `${first.algorithm} · ${first.bits} 位 · ${first.digestHex.length} 个十六进制字符`;
    const diff = Array.from(first.digestHex).filter((char, index) => char !== second.digestHex[index]).length;
    const percent = Math.round((diff / first.digestHex.length) * 100);
    $('#hashDiff').textContent = `只在原文末尾加一个空格：${diff}/${first.digestHex.length} 个十六进制字符不同（${percent}%）。`;
    setStatus(status, `✅ ${first.algorithm}。${first.note}`, 'ok');
  } catch (error) {
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

/* ---------- 04 对称加密 ---------- */

const SYMMETRIC_NOTES = {
  'AES-GCM': '推荐：认证加密（AEAD），同时保证机密性与完整性；IV 必须随机且不可复用。',
  'AES-CBC': '仅加密，不防篡改；实际系统需配合 HMAC，或直接改用 GCM。',
  'AES-ECB': '不要使用：相同明文块会得到相同密文块，会泄露数据模式。仅作教学对比。',
  'CHACHA20-POLY1305': '现代 AEAD 流密码，无 AES 硬件加速时性能更好，移动端常用。',
  'DES-CBC': '已淘汰：56 位密钥可被暴力破解，仅用于理解历史。',
  '3DES-CBC': '已不推荐：块长仅 64 位，逐步退出历史舞台。',
};

const symAlgorithm = $('#symAlgorithm');

function resetSymLab() {
  $('#symCiphertext').value = '';
  $('#symIv').value = '';
  $('#symKeyHex').value = '';
  $('#symDecrypted').value = '';
  $('#symNote').textContent = SYMMETRIC_NOTES[symAlgorithm.value] || '';
  $('#symIv').placeholder = symAlgorithm.value === 'AES-ECB' ? 'ECB 不需要 IV' : '';
  setStatus($('#symStatus'), '', '');
}

symAlgorithm?.addEventListener('change', resetSymLab);
resetSymLab();

$('#symEncrypt')?.addEventListener('click', () => withBusy($('#symEncrypt'), async () => {
  const status = $('#symStatus');
  try {
    const data = await api('/api/crypto/symmetric/encrypt', {
      algorithm: symAlgorithm.value,
      plaintext: $('#symPlaintext').value,
      password: $('#symPassword').value,
    });
    $('#symCiphertext').value = data.ciphertext;
    $('#symIv').value = data.iv;
    $('#symKeyHex').value = data.keyHex;
    $('#symDecrypted').value = '';
    setStatus(status, `✅ 加密完成，派生密钥 ${data.keyBits} 位。${data.note}`, 'ok');
  } catch (error) {
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

$('#symTamper')?.addEventListener('click', () => {
  const field = $('#symCiphertext');
  if (!field.value) {
    toast('请先点“加密”生成密文');
    return;
  }
  const chars = field.value.split('');
  const index = Math.max(1, Math.min(Math.floor(chars.length / 3), chars.length - 1));
  chars[index] = chars[index] === 'A' ? 'B' : 'A';
  field.value = chars.join('');
  setStatus($('#symStatus'), '已改动密文中的一个字符。现在点“解密”：AEAD 会直接报认证失败，CBC 可能报填充错误。', '');
});

$('#symDecrypt')?.addEventListener('click', () => withBusy($('#symDecrypt'), async () => {
  const status = $('#symStatus');
  try {
    const data = await api('/api/crypto/symmetric/decrypt', {
      algorithm: symAlgorithm.value,
      ciphertext: $('#symCiphertext').value,
      password: $('#symPassword').value,
      iv: $('#symIv').value,
    });
    $('#symDecrypted').value = data.plaintext;
    setStatus(status, '✅ 解密成功：口令、IV、密文完全匹配。', 'ok');
  } catch (error) {
    $('#symDecrypted').value = '';
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

/* ---------- 05 非对称加密 ---------- */

async function generateKeyPair(algorithm) {
  return api('/api/crypto/asymmetric/keys', { algorithm });
}

$('#rsaKeygen')?.addEventListener('click', () => withBusy($('#rsaKeygen'), async () => {
  const status = $('#rsaStatus');
  try {
    const data = await generateKeyPair('RSA');
    $('#rsaPublic').value = data.publicKey;
    $('#rsaPrivate').value = data.privateKey;
    $('#rsaCiphertext').value = '';
    $('#rsaDecrypted').value = '';
    setStatus(status, `✅ 密钥对已生成。${data.note}`, 'ok');
  } catch (error) {
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

$('#rsaEncryptBtn')?.addEventListener('click', () => withBusy($('#rsaEncryptBtn'), async () => {
  const status = $('#rsaStatus');
  try {
    const data = await api('/api/crypto/asymmetric/rsa/encrypt', {
      plaintext: $('#rsaPlaintext').value,
      publicKey: $('#rsaPublic').value,
    });
    $('#rsaCiphertext').value = data.ciphertext;
    setStatus(status, '✅ 已用公钥加密。只有配对的私钥能解开。', 'ok');
  } catch (error) {
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

$('#rsaDecryptBtn')?.addEventListener('click', () => withBusy($('#rsaDecryptBtn'), async () => {
  const status = $('#rsaStatus');
  try {
    const data = await api('/api/crypto/asymmetric/rsa/decrypt', {
      ciphertext: $('#rsaCiphertext').value,
      privateKey: $('#rsaPrivate').value,
    });
    $('#rsaDecrypted').value = data.plaintext;
    setStatus(status, '✅ 私钥解密成功。窃听者即使拿到公钥和密文也无法还原。', 'ok');
  } catch (error) {
    $('#rsaDecrypted').value = '';
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

/* ---------- 06 数字签名 ---------- */

const signAlgorithm = $('#signAlgorithm');

function resetSignLab() {
  $('#signPublic').value = '';
  $('#signPrivate').value = '';
  $('#signSignature').value = '';
  $('#signResult').hidden = true;
  setStatus($('#signStatus'), '', '');
}

signAlgorithm?.addEventListener('change', resetSignLab);

$('#signKeygen')?.addEventListener('click', () => withBusy($('#signKeygen'), async () => {
  const status = $('#signStatus');
  try {
    const data = await generateKeyPair(signAlgorithm.value);
    $('#signPublic').value = data.publicKey;
    $('#signPrivate').value = data.privateKey;
    $('#signSignature').value = '';
    $('#signResult').hidden = true;
    setStatus(status, `✅ ${signAlgorithm.value} 密钥对已生成。${data.note}`, 'ok');
  } catch (error) {
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

$('#signRun')?.addEventListener('click', () => withBusy($('#signRun'), async () => {
  const status = $('#signStatus');
  try {
    const data = await api('/api/crypto/asymmetric/sign', {
      algorithm: signAlgorithm.value,
      message: $('#signMessage').value,
      privateKey: $('#signPrivate').value,
    });
    $('#signSignature').value = data.signature;
    $('#signResult').hidden = true;
    setStatus(status, `✅ 签名完成（${data.algorithm}）。现在可以改消息再验签试试。`, 'ok');
  } catch (error) {
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

$('#signVerify')?.addEventListener('click', () => withBusy($('#signVerify'), async () => {
  const status = $('#signStatus');
  const badge = $('#signResult');
  try {
    const data = await api('/api/crypto/asymmetric/verify', {
      algorithm: signAlgorithm.value,
      message: $('#signMessage').value,
      signature: $('#signSignature').value,
      publicKey: $('#signPublic').value,
    });
    badge.hidden = false;
    badge.className = `badge ${data.valid ? 'ok' : 'error'}`;
    badge.textContent = data.valid ? '✅ 验签通过：消息与签名匹配' : '❌ 验签失败：消息或签名被改过';
    setStatus(status, data.valid ? '签名确实由对应私钥生成，且消息未被篡改。' : '修改消息或签名后，验签必然失败——这正是签名保护完整性的方式。', data.valid ? 'ok' : 'error');
  } catch (error) {
    badge.hidden = true;
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

/* ---------- 07 MAC 与口令存储 ---------- */

$('#hmacRun')?.addEventListener('click', () => withBusy($('#hmacRun'), async () => {
  const status = $('#hmacStatus');
  try {
    const data = await api('/api/crypto/hash', {
      text: $('#hmacMessage').value,
      algorithm: 'HMAC-SHA256',
      key: $('#hmacKey').value,
    });
    $('#hmacDigest').value = data.digestHex;
    setStatus(status, `✅ ${data.note}`, 'ok');
  } catch (error) {
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

$('#kdfRun')?.addEventListener('click', () => withBusy($('#kdfRun'), async () => {
  const status = $('#kdfStatus');
  const iterations = Number.parseInt($('#kdfIterations').value, 10);
  try {
    const data = await api('/api/crypto/kdf/pbkdf2', {
      password: $('#kdfPassword').value,
      iterations: Number.isFinite(iterations) ? iterations : 120000,
    });
    $('#kdfSalt').value = data.saltHex;
    $('#kdfHash').value = data.hashHex;
    setStatus(status, `✅ 迭代 ${data.iterations} 次。${data.note}`, 'ok');
  } catch (error) {
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

$('#bcryptRun')?.addEventListener('click', () => withBusy($('#bcryptRun'), async () => {
  const status = $('#bcryptStatus');
  try {
    const data = await api('/api/crypto/password/hash', { password: $('#bcryptPassword').value });
    $('#bcryptHash').value = data.hash;
    setStatus(status, `✅ 已生成哈希。${data.note}`, 'ok');
  } catch (error) {
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

$('#bcryptVerifyRun')?.addEventListener('click', () => withBusy($('#bcryptVerifyRun'), async () => {
  const status = $('#bcryptStatus');
  try {
    const data = await api('/api/crypto/password/verify', {
      password: $('#bcryptCheckPassword').value,
      hash: $('#bcryptHash').value,
    });
    setStatus(status, data.match ? '✅ 校验通过：口令与哈希匹配。' : '❌ 校验失败：口令不对。', data.match ? 'ok' : 'error');
  } catch (error) {
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

/* ---------- 08 密钥交换 ---------- */

$('#ecdhRun')?.addEventListener('click', () => withBusy($('#ecdhRun'), async () => {
  const status = $('#ecdhStatus');
  const badge = $('#ecdhEqual');
  try {
    const data = await api('/api/crypto/exchange/ecdh');
    $('#ecdhAlicePub').value = data.alicePublicKey;
    $('#ecdhBobPub').value = data.bobPublicKey;
    $('#ecdhAliceSecret').value = data.aliceSharedSecretHex;
    $('#ecdhBobSecret').value = data.bobSharedSecretHex;
    $('#ecdhDerived').value = data.derivedAesKeyHex;
    badge.hidden = false;
    badge.className = `badge ${data.equal ? 'ok' : 'error'}`;
    badge.textContent = data.equal ? '✅ 双方共享秘密一致' : '❌ 共享秘密不一致';
    setStatus(status, `✅ ${data.note}`, 'ok');
  } catch (error) {
    badge.hidden = true;
    setStatus(status, `❌ ${error.message}`, 'error');
  }
}));

/* ---------- 随堂自测 ---------- */

document.addEventListener('click', (event) => {
  const option = event.target.closest('.quiz-option');
  if (!option) return;
  const question = option.closest('.quiz-q');
  if (!question || question.dataset.answered) return;
  question.dataset.answered = '1';
  question.querySelectorAll('.quiz-option').forEach((button) => {
    button.disabled = true;
    if (button.dataset.correct === 'true') button.classList.add('correct');
  });
  if (option.dataset.correct !== 'true') option.classList.add('wrong');
  question.querySelector('.quiz-explain')?.removeAttribute('hidden');
});

/* ---------- 目录高亮 ---------- */

const main = $('#cryptoMain');
const navLinks = Array.from(document.querySelectorAll('#lessonNav a'));
const sections = navLinks
  .map((link) => document.querySelector(link.getAttribute('href')))
  .filter(Boolean);

if (main && 'IntersectionObserver' in window) {
  const observer = new IntersectionObserver((entries) => {
    for (const entry of entries) {
      if (!entry.isIntersecting) continue;
      navLinks.forEach((link) => {
        link.classList.toggle('active', link.getAttribute('href') === `#${entry.target.id}`);
      });
    }
  }, { root: main, rootMargin: '-8% 0px -74% 0px', threshold: 0 });
  sections.forEach((section) => observer.observe(section));
}
