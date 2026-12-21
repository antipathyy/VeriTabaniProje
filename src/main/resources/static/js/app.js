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
    hideMessage('auth-message');

    if (tab === 'login') {
        tabs[0].classList.add('active');
        document.getElementById('login-form').classList.remove('hidden');
        document.getElementById('register-form').classList.add('hidden');
    } else {
        tabs[1].classList.add('active');
        document.getElementById('login-form').classList.add('hidden');
        document.getElementById('register-form').classList.remove('hidden');
    }
}

async function handleLogin(e) {
    e.preventDefault();
    const kullaniciAdi = document.getElementById('login-username').value.trim();
    const sifre = document.getElementById('login-password').value;

    try {
        const res = await fetch('/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ kullaniciAdi, sifre })
        });
        const data = await res.json();

        if (!res.ok) {
            showMessage('auth-message', data.mesaj || 'Giriş başarısız.', 'error');
            return;
        }

        saveSession(data);
        showApp();
    } catch {
        showMessage('auth-message', 'Sunucuya bağlanılamadı.', 'error');
    }
}

async function handleRegister(e) {
    e.preventDefault();
    const kullaniciAdi = document.getElementById('reg-username').value.trim();
    const sifre = document.getElementById('reg-password').value;
    const rol = document.getElementById('reg-role').value;

    try {
        const res = await fetch('/api/auth/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ kullaniciAdi, sifre, rol })
        });
        const data = await res.json();

        if (!res.ok) {
            showMessage('auth-message', data.mesaj || 'Kayıt başarısız.', 'error');
            return;
        }

        saveSession(data);
        showApp();
    } catch {
        showMessage('auth-message', 'Sunucuya bağlanılamadı.', 'error');
    }
}

function saveSession(data) {
    localStorage.setItem('token', data.token);
    localStorage.setItem('kullaniciAdi', data.kullaniciAdi);
    localStorage.setItem('rol', data.rol);
}

function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('kullaniciAdi');
    localStorage.removeItem('rol');
    showAuth();
}

function showAuth() {
    document.getElementById('auth-screen').classList.remove('hidden');
    document.getElementById('app-screen').classList.add('hidden');
}

function showApp() {
    document.getElementById('auth-screen').classList.add('hidden');
    document.getElementById('app-screen').classList.remove('hidden');

    const user = localStorage.getItem('kullaniciAdi') || 'Kullanıcı';
    const rol = localStorage.getItem('rol') || '';
    document.getElementById('user-name').textContent = user;
    document.getElementById('user-role').textContent = rol;
    document.getElementById('user-avatar').textContent = user.charAt(0).toUpperCase();

    loadStats();
    const firstBtn = document.querySelector('.nav-item');
    loadSection('odalar', firstBtn);
}

async function fetchWithAuth(url) {
    return fetch(url, {
        headers: {
            'Authorization': 'Bearer ' + localStorage.getItem('token')
        }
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
        try {
            const res = await fetchWithAuth(item.url);
            if (res.ok) {
                const data = await res.json();
                document.getElementById(item.id).textContent = Array.isArray(data) ? data.length : '—';
            }
        } catch {
            document.getElementById(item.id).textContent = '—';
        }
    }
}

async function loadSection(sectionKey, btnElement) {
    currentSection = sectionKey;
    const config = SECTIONS[sectionKey];
    if (!config) return;

    document.querySelectorAll('.nav-item').forEach(b => b.classList.remove('active'));
    if (btnElement) btnElement.classList.add('active');

    document.getElementById('page-title').textContent = config.title;
    document.getElementById('page-subtitle').textContent = config.subtitle;
    document.getElementById('search-input').value = '';
    hideMessage('app-message');

    const thead = document.getElementById('table-head');
    const tbody = document.getElementById('table-body');
    thead.innerHTML = '';
    tbody.innerHTML = '<tr><td class="empty">Veriler yükleniyor...</td></tr>';

    try {
        const res = await fetchWithAuth(config.endpoint);

        if (res.status === 401 || res.status === 403) {
            logout();
            showMessage('auth-message', 'Oturum süresi doldu, lütfen tekrar giriş yapın.', 'error');
            return;
        }

        if (!res.ok) {
            const errData = await res.json().catch(() => ({}));
            currentRows = [];
            tbody.innerHTML = '<tr><td class="empty">Veriler alınamadı.</td></tr>';
            showMessage('app-message', errData.mesaj || 'İstek başarısız oldu.', 'error');
            return;
        }

        const data = await res.json();
        currentRows = Array.isArray(data) ? data : [];
        renderTable(currentRows);
    } catch {
        currentRows = [];
        tbody.innerHTML = '<tr><td class="empty">Sunucuya bağlanılamadı.</td></tr>';
        showMessage('app-message', 'Sunucuya bağlanılamadı.', 'error');
    }
}

function refreshCurrentSection() {
    loadStats();
    const activeBtn = document.querySelector('.nav-item.active');
    loadSection(currentSection, activeBtn);
}

function filterTable() {
    const query = document.getElementById('search-input').value.trim().toLowerCase();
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
    document.getElementById('record-count').textContent = `${rows.length} kayıt listeleniyor`;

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
    el.textContent = text;
    el.className = `message ${type}`;
}

function hideMessage(elementId) {
    const el = document.getElementById(elementId);
    el.className = 'message hidden';
}
async function rezervasyonIptal(rezId) {
    const methodSirasi = ["PATCH", "PUT", "DELETE"];
    let sonHata = `İptal işlemi başarısız.`;

    for (const method of methodSirasi) {
        const url = method === "DELETE"
            ? `/api/rezervasyonlar/${rezId}`
            : `/api/rezervasyonlar/${rezId}/iptal`;

        try {
            const res = await fetch(url, {
                method,
                headers: headers()
            });

            const rawText = await res.text().catch(() => "");
            let data = {};
            try { data = rawText ? JSON.parse(rawText) : {}; } catch (_) { data = {}; }

            if (res.ok) {
                mesajYaz("rez-mesaj", `Rezervasyon #${rezId} iptal edildi.`, "ok");
                await Promise.all([odalarYukle(), benimRezervasyonlariYukle()]);
                return;
            }

            sonHata = data.mesaj || data.message || data.error || (rawText && rawText.length < 200 ? rawText : "") || `HTTP ${res.status}`;
            if (res.status !== 405) break;
        } catch (_) {
            sonHata = "Sunucuya ulaşılamadı.";
            break;
        }
    }

    mesajYaz("rez-mesaj", `İptal başarısız: ${sonHata}`, "err");
}
fetch("/api/rezervasyonlar/benim", {
    headers: { Authorization: "Bearer " + localStorage.getItem("token") }
}).then(r => console.log("BENIM:", r.status));
