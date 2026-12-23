const SECTIONS = {
    'odalar': {
        title: 'Odalar',
        subtitle: 'Otel odalarının güncel durumları ve oda tipi bilgileri',
        endpoint: '/api/odalar'
    },
    'oda-tipleri': {
        title: 'Oda Tipleri',
        subtitle: 'Tanımlı oda kategorileri ve temel fiyatlandırma',
        endpoint: '/api/oda-tipleri'
    },
    'misafirler': {
        title: 'Misafirler',
        subtitle: 'Sisteme kayıtlı tüm misafir profilleri',
        endpoint: '/api/misafirler'
    },
    'rezervasyonlar': {
        title: 'Rezervasyonlar',
        subtitle: 'Aktif, onaylanan ve geçmiş rezervasyon kayıtları',
        endpoint: '/api/rezervasyonlar'
    },
    'konaklamalar': {
        title: 'Konaklamalar',
        subtitle: 'Check-in ve check-out işlemleri',
        endpoint: '/api/konaklamalar'
    },
    'odemeler': {
        title: 'Ödemeler',
        subtitle: 'Tamamlanan ödeme kayıtları ve tutarlar',
        endpoint: '/api/odemeler'
    },
    'ek-hizmetler': {
        title: 'Ek Hizmetler',
        subtitle: 'Otel tarafından sunulan ekstra hizmetler',
        endpoint: '/api/ek-hizmetler'
    },
    'temizlik-kayitlari': {
        title: 'Temizlik Kayıtları',
        subtitle: 'Oda temizlik ve bakım geçmişi',
        endpoint: '/api/temizlik-kayitlari'
    }
};

const COLUMN_LABELS = {
    id: 'ID',
    odaNo: 'Oda No',
    odaTipi: 'Oda Tipi',
    tipAdi: 'Tip Adı',
    temelFiyat: 'Temel Fiyat',
    misafir: 'Misafir',
    oda: 'Oda',
    girisTarihi: 'Giriş Tarihi',
    cikisTarihi: 'Çıkış Tarihi',
    kisiSayisi: 'Kişi Sayısı',
    olusturmaTarihi: 'Oluşturma Tarihi',
    tcPasaportNo: 'TC / Pasaport',
    dogumTarihi: 'Doğum Tarihi',
    iseGirisTarihi: 'İşe Giriş',
    kullaniciAdi: 'Kullanıcı Adı',
    aciklama: 'Açıklama',
    kat: 'Kat',
    kapasite: 'Kapasite',
    durum: 'Durum',
    rol: 'Rol',
    ad: 'Ad',
    soyad: 'Soyad',
    eposta: 'E-posta',
    telefon: 'Telefon',
    tutar: 'Tutar',
    yontem: 'Ödeme Yöntemi',
    tarih: 'Tarih'
};

let currentSection = 'odalar';
let currentRows = [];

document.addEventListener('DOMContentLoaded', () => {
    const token = localStorage.getItem('token');
    if (token) {
        showApp();
    } else {
        showAuth();
    }
});

function switchAuthTab(tab) {
    const tabs = document.querySelectorAll('.auth-tab');
    tabs.forEach(t => t.classList.remove('active'));
    hideMessage('auth-mesaj');

    const loginForm = document.getElementById('giris-form');
    const registerForm = document.getElementById('uye-form');

    if (tab === 'login') {
        tabs[0]?.classList.add('active');
        loginForm?.removeAttribute('hidden');
        registerForm?.setAttribute('hidden', '');
    } else {
        tabs[1]?.classList.add('active');
        loginForm?.setAttribute('hidden', '');
        registerForm?.removeAttribute('hidden');
    }
}

function headers(extra = {}) {
    const token = localStorage.getItem('token');
    return {
        ...(token ? { 'Authorization': 'Bearer ' + token } : {}),
        ...extra
    };
}

async function girisYap(e) {
    e.preventDefault();
    hideMessage('auth-mesaj');

    const kullaniciAdi = document.getElementById('giris-mail')?.value.trim() || '';
    const sifre = document.getElementById('giris-sifre')?.value || '';

    try {
        const res = await fetch('/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ kullaniciAdi, sifre })
        });
        const data = await res.json().catch(() => ({}));

        if (!res.ok) {
            showMessage('auth-mesaj', data.mesaj || data.message || 'Giriş başarısız.', 'error');
            return;
        }

        saveSession(data);
        if (typeof modalKapat === 'function') modalKapat();
        showApp();
    } catch {
        showMessage('auth-mesaj', 'Sunucuya bağlanılamadı.', 'error');
    }
}

async function uyeOl(e) {
    e.preventDefault();
    hideMessage('auth-mesaj');

    const payload = {
        kullaniciAdi: document.getElementById('uye-kullanici')?.value.trim() || '',
        sifre: document.getElementById('uye-sifre')?.value || '',
        ad: document.getElementById('uye-ad')?.value.trim() || '',
        soyad: document.getElementById('uye-soyad')?.value.trim() || '',
        tcPasaportNo: document.getElementById('uye-tc-pasaport')?.value.trim() || '',
        eposta: (document.getElementById('uye-mail')?.value.trim() || '').toLowerCase(),
        telefon: document.getElementById('uye-telefon')?.value.trim() || null,
        dogumTarihi: document.getElementById('uye-dogum-tarihi')?.value || null
    };

    if (!payload.kullaniciAdi || !payload.sifre || !payload.ad || !payload.soyad
        || !payload.tcPasaportNo || !payload.eposta || !payload.dogumTarihi) {
        showMessage('auth-mesaj', 'Ad, soyad, TC/pasaport no, e-posta, doğum tarihi ve şifre zorunludur.', 'error');
        return;
    }

    try {
        const res = await fetch('/api/auth/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json().catch(() => ({}));

        if (!res.ok) {
            showMessage('auth-mesaj', data.mesaj || data.message || 'Kayıt başarısız.', 'error');
            return;
        }

        saveSession(data);
        document.getElementById('uye-form')?.reset();
        if (typeof modalKapat === 'function') modalKapat();
        showApp();
    } catch {
        showMessage('auth-mesaj', 'Sunucuya bağlanılamadı.', 'error');
    }
}

function saveSession(data) {
    if (data.token) localStorage.setItem('token', data.token);
    if (data.kullaniciAdi) localStorage.setItem('kullaniciAdi', data.kullaniciAdi);
    if (data.rol) localStorage.setItem('rol', data.rol);
}

function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('kullaniciAdi');
    localStorage.removeItem('rol');
    showAuth();
}

function showAuth() {
    document.getElementById('auth-screen')?.classList.remove('hidden');
    document.getElementById('app-screen')?.classList.add('hidden');
}

function showApp() {
    document.getElementById('auth-screen')?.classList.add('hidden');
    document.getElementById('app-screen')?.classList.remove('hidden');

    const user = localStorage.getItem('kullaniciAdi') || 'Kullanıcı';
    const rol = localStorage.getItem('rol') || '';

    const userNameEl = document.getElementById('user-name');
    const userRoleEl = document.getElementById('user-role');
    const userAvatarEl = document.getElementById('user-avatar');

    if (userNameEl) userNameEl.textContent = user;
    if (userRoleEl) userRoleEl.textContent = rol;
    if (userAvatarEl) userAvatarEl.textContent = user.charAt(0).toUpperCase();

    loadStats();
    const firstBtn = document.querySelector('.nav-item');
    loadSection('odalar', firstBtn);
}

async function fetchWithAuth(url) {
    return fetch(url, {
        headers: headers()
    });
}

async function loadStats() {
    const endpoints = [
        { id: 'stat-odalar', url: '/api/odalar' },
        { id: 'stat-misafirler', url: '/api/misafirler' },
        { id: 'stat-rezervasyonlar', url: '/api/rezervasyonlar' },
        { id: 'stat-odemeler', url: '/api/odemeler' }
    ];

    for (const item of endpoints) {
        const el = document.getElementById(item.id);
        if (!el) continue;
        try {
            const res = await fetchWithAuth(item.url);
            if (res.ok) {
                const data = await res.json();
                el.textContent = Array.isArray(data) ? data.length : '—';
            }
        } catch {
            el.textContent = '—';
        }
    }
}

async function loadSection(sectionKey, btnElement) {
    currentSection = sectionKey;
    const config = SECTIONS[sectionKey];
    if (!config) return;

    document.querySelectorAll('.nav-item').forEach(b => b.classList.remove('active'));
    if (btnElement) btnElement.classList.add('active');

    const titleEl = document.getElementById('page-title');
    const subtitleEl = document.getElementById('page-subtitle');
    const searchEl = document.getElementById('search-input');
    if (titleEl) titleEl.textContent = config.title;
    if (subtitleEl) subtitleEl.textContent = config.subtitle;
    if (searchEl) searchEl.value = '';
    hideMessage('app-message');

    const thead = document.getElementById('table-head');
    const tbody = document.getElementById('table-body');
    if (thead) thead.innerHTML = '';
    if (tbody) tbody.innerHTML = '<tr><td class="empty">Veriler yükleniyor...</td></tr>';

    try {
        const res = await fetchWithAuth(config.endpoint);

        if (res.status === 401 || res.status === 403) {
            logout();
            showMessage('auth-mesaj', 'Oturum süresi doldu, lütfen tekrar giriş yapın.', 'error');
            return;
        }

        if (!res.ok) {
            const errData = await res.json().catch(() => ({}));
            currentRows = [];
            if (tbody) tbody.innerHTML = '<tr><td class="empty">Veriler alınamadı.</td></tr>';
            showMessage('app-message', errData.mesaj || 'İstek başarısız oldu.', 'error');
            return;
        }

        const data = await res.json();
        currentRows = Array.isArray(data) ? data : [];
        renderTable(currentRows);
    } catch {
        currentRows = [];
        if (tbody) tbody.innerHTML = '<tr><td class="empty">Sunucuya bağlanılamadı.</td></tr>';
        showMessage('app-message', 'Sunucuya bağlanılamadı.', 'error');
    }
}

function refreshCurrentSection() {
    loadStats();
    const activeBtn = document.querySelector('.nav-item.active');
    loadSection(currentSection, activeBtn);
}

function filterTable() {
    const query = (document.getElementById('search-input')?.value || '').trim().toLowerCase();
    if (!query) {
        renderTable(currentRows);
        return;
    }

    const filtered = currentRows.filter(row =>
        Object.values(row).some(val =>
            String(formatPlainValue(val)).toLowerCase().includes(query)
        )
    );
    renderTable(filtered);
}

function formatColumnName(col) {
    if (COLUMN_LABELS[col]) return COLUMN_LABELS[col];
    return col
        .replace(/([A-Z])/g, ' $1')
        .replace(/^./, s => s.toUpperCase());
}

function renderTable(rows) {
    const thead = document.getElementById('table-head');
    const tbody = document.getElementById('table-body');
    const countEl = document.getElementById('record-count');
    if (countEl) countEl.textContent = `${rows.length} kayıt listeleniyor`;

    if (!thead || !tbody) return;

    if (!rows.length) {
        thead.innerHTML = '';
        tbody.innerHTML = '<tr><td class="empty">Gösterilecek kayıt bulunamadı.</td></tr>';
        return;
    }

    const columns = Object.keys(rows[0]);
    thead.innerHTML = '<tr>' + columns.map(col => `<th>${formatColumnName(col)}</th>`).join('') + '</tr>';

    tbody.innerHTML = rows.map(row => {
        const cells = columns.map(col => `<td>${formatCell(col, row[col])}</td>`).join('');
        return `<tr>${cells}</tr>`;
    }).join('');
}

function formatPlainValue(val) {
    if (val === null || val === undefined) return '';
    if (typeof val === 'object') {
        if (val.ad && val.soyad) return `${val.ad} ${val.soyad}`;
        if (val.ad) return val.ad;
        if (val.odaNo) return val.odaNo;
        if (val.tipAdi) return val.tipAdi;
        if (val.id !== undefined) return `#${val.id}`;
        return JSON.stringify(val);
    }
    return String(val);
}

function formatCell(col, val) {
    if (val === null || val === undefined) return '<span style="color:#52525b">—</span>';

    if (typeof val === 'object') {
        if (val.ad && val.soyad) return `${val.ad} ${val.soyad}`;
        if (val.ad) return val.ad;
        if (val.odaNo) return `Oda ${val.odaNo}`;
        if (val.tipAdi) return val.tipAdi;
        if (val.id !== undefined) return `#${val.id}`;
        return JSON.stringify(val);
    }

    const str = String(val);
    const upper = str.toUpperCase();

    if (col.toLowerCase().includes('durum') || col.toLowerCase().includes('rol')) {
        let dotClass = 'dot-blue';
        if (['BOS', 'AKTIF', 'ONAYLI', 'ONAYLANDI', 'TAMAMLANDI', 'TEMIZ', 'ODENDI'].includes(upper)) {
            dotClass = 'dot-green';
        } else if (['BEKLEMEDE', 'BEKLIYOR', 'TEMIZLENIYOR', 'BAKIMDA', 'PERSONEL'].includes(upper)) {
            dotClass = 'dot-yellow';
        } else if (['DOLU', 'IPTAL', 'KIRLI', 'PASIF'].includes(upper)) {
            dotClass = 'dot-red';
        }
        return `<span class="status-badge"><span class="status-dot ${dotClass}"></span>${str}</span>`;
    }

    if (/^\d{4}-\d{2}-\d{2}T/.test(str)) {
        const d = new Date(str);
        if (!isNaN(d)) {
            return d.toLocaleString('tr-TR', {
                day: '2-digit',
                month: 'short',
                year: 'numeric',
                hour: '2-digit',
                minute: '2-digit'
            });
        }
    }

    if (/^\d{4}-\d{2}-\d{2}$/.test(str)) {
        const d = new Date(str + 'T00:00:00');
        if (!isNaN(d)) {
            return d.toLocaleDateString('tr-TR', {
                day: '2-digit',
                month: 'short',
                year: 'numeric'
            });
        }
    }

    return str;
}

function showMessage(elementId, text, type) {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.textContent = text;
    el.removeAttribute('hidden');
    el.className = `message ${type}`;
}

function hideMessage(elementId) {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.setAttribute('hidden', '');
    el.className = 'message hidden';
}

function mesajYaz(elementId, text, type) {
    showMessage(elementId, text, type === 'ok' ? 'success' : 'error');
}

async function rezervasyonIptal(rezId) {
    const methodSirasi = ['PATCH', 'PUT', 'DELETE'];
    let sonHata = 'İptal işlemi başarısız.';

    for (const method of methodSirasi) {
        const url = method === 'DELETE'
            ? `/api/rezervasyonlar/${rezId}`
            : `/api/rezervasyonlar/${rezId}/iptal`;

        try {
            const res = await fetch(url, {
                method,
                headers: headers()
            });

            const rawText = await res.text().catch(() => '');
            let data = {};
            try { data = rawText ? JSON.parse(rawText) : {}; } catch (_) { data = {}; }

            if (res.ok) {
                mesajYaz('
