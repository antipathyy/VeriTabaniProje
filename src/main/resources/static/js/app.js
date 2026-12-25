const el = id => document.getElementById(id);
const oturum = () => ({ token: localStorage.getItem("token"), rol: localStorage.getItem("rol"), ad: localStorage.getItem("kullaniciAdi") });
const personelMi = () => ["RESEPSIYON", "YONETICI"].includes(oturum().rol);

let odaTipleri = [];
let ekHizmetler = [];
let resepsiyonAktif = "bugun";
let yonetimAktif = "odalar";
let yonetimKayitlari = [];
let duzenlenenId = null;

function temizle(deger) {
    return String(deger ?? "-").replace(/[&<>"']/g, k => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[k]));
}

const para = deger => Number(deger || 0).toLocaleString("tr-TR", { style: "currency", currency: "TRY" });
const tarih = deger => deger ? new Date(deger.length === 10 ? deger + "T00:00:00" : deger).toLocaleDateString("tr-TR") : "-";
const saat = deger => deger ? new Date(deger).toLocaleString("tr-TR", { dateStyle: "short", timeStyle: "short" }) : "-";

function gunEkle(gun) {
    const t = new Date();
    t.setDate(t.getDate() + gun);
    return `${t.getFullYear()}-${String(t.getMonth() + 1).padStart(2, "0")}-${String(t.getDate()).padStart(2, "0")}`;
}

function rozet(durum) {
    const yesil = ["BOS", "ONAYLI", "TAMAMLANDI"];
    const kirmizi = ["DOLU", "IPTAL", "BAKIMDA"];
    const sinif = yesil.includes(durum) ? "ok" : kirmizi.includes(durum) ? "err" : "wait";
    return `<span class="badge badge-${sinif}">${temizle(durum)}</span>`;
}

function tablo(basliklar, satirlar, bos = "Kayıt bulunamadı.") {
    if (!satirlar.length) return `<div class="alert alert-wait">${bos}</div>`;
    return `<table><thead><tr>${basliklar.map(b => `<th>${b}</th>`).join("")}</tr></thead>
        <tbody>${satirlar.map(s => `<tr>${s.map(h => `<td>${h}</td>`).join("")}</tr>`).join("")}</tbody></table>`;
}

function mesajYaz(metin, hata = false, id = "genel-mesaj") {
    const kutu = el(id);
    kutu.hidden = false;
    kutu.className = `alert ${hata ? "alert-err" : "alert-ok"}`;
    kutu.textContent = metin;
    if (id === "genel-mesaj") kutu.scrollIntoView({ behavior: "smooth", block: "center" });
}

async function api(yol, metot = "GET", govde) {
    const basliklar = {};
    if (oturum().token) basliklar.Authorization = `Bearer ${oturum().token}`;
    if (govde) basliklar["Content-Type"] = "application/json";

    const yanit = await fetch("/api" + yol, { method: metot, headers: basliklar, body: govde && JSON.stringify(govde) })
        .catch(() => { throw new Error("Sunucuya ulaşılamadı."); });
    const metin = await yanit.text();
    const veri = metin ? JSON.parse(metin) : null;

    if (yanit.status === 401 && oturum().token) cikisYap();
    if (!yanit.ok) throw new Error(veri?.mesaj || `İşlem başarısız (${yanit.status}).`);
    return veri;
}

async function calistir(islem, basari) {
    try {
        await islem();
        if (basari) mesajYaz(basari);
    } catch (hata) {
        mesajYaz(hata.message, true);
    }
}

function modalAc() {
    authSekme("giris");
    el("auth-modal").hidden = false;
}

function modalKapat() {
    el("auth-modal").hidden = true;
}

function authSekme(sekme) {
    el("tab-giris").classList.toggle("aktif", sekme === "giris");
    el("tab-uye").classList.toggle("aktif", sekme === "uye");
    el("giris-form").hidden = sekme !== "giris";
    el("uye-form").hidden = sekme !== "uye";
    el("auth-mesaj").hidden = true;
}

async function oturumAc(olay, yol) {
    olay.preventDefault();
    try {
        const veri = await api(yol, "POST", Object.fromEntries(new FormData(olay.target)));
        localStorage.setItem("token", veri.token);
        localStorage.setItem("rol", veri.rol);
        localStorage.setItem("kullaniciAdi", veri.kullaniciAdi);
        olay.target.reset();
        modalKapat();
        await ekraniKur();
    } catch (hata) {
        mesajYaz(hata.message, true, "auth-mesaj");
    }
}

const girisYap = olay => oturumAc(olay, "/auth/login");
const uyeOl = olay => oturumAc(olay, "/auth/register");

function cikisYap() {
    ["token", "rol", "kullaniciAdi"].forEach(a => localStorage.removeItem(a));
    ekraniKur();
}

async function ekraniKur() {
    const { token, rol, ad } = oturum();
    el("oturum-etiket").textContent = token ? `${ad} (${rol})` : "Ziyaretçi";
    el("giris-ac-btn").hidden = Boolean(token);
    el("cikis-btn").hidden = !token;
    document.querySelectorAll("[data-rol]").forEach(e => e.hidden = !token || !e.dataset.rol.split(" ").includes(rol));
    el("oda-sonuc").innerHTML = "";

    await calistir(async () => {
        await tipleriYukle();
        if (rol === "MISAFIR") await benimYukle();
        if (personelMi()) {
            const [misafirler, hizmetler] = await Promise.all([api("/misafirler"), api("/ek-hizmetler")]);
            ekHizmetler = hizmetler;
            el("ara-misafir").innerHTML = misafirler.map(m => `<option value="${m.id}">${temizle(m.ad)} ${temizle(m.soyad)}</option>`).join("");
            await resepsiyonYukle();
        }
        if (rol === "YONETICI") await yonetimSekme(yonetimAktif);
    });
}

async function tipleriYukle() {
    odaTipleri = await api("/oda-tipleri");
    el("ara-tip").innerHTML = `<option value="">Tümü</option>` + odaTipleri.map(t => `<option value="${t.id}">${temizle(t.tipAdi)}</option>`).join("");
}

function odaAra(olay) {
    olay?.preventDefault();
    return calistir(async () => {
        const tip = el("ara-tip").value;
        const kisi = Number(el("ara-kisi").value);
        const odalar = (await api(`/odalar/bos?giris=${el("ara-giris").value}&cikis=${el("ara-cikis").value}${tip ? `&odaTipiId=${tip}` : ""}`))
            .filter(o => o.kapasite >= kisi);
        el("oda-sonuc").innerHTML = odalar.map(o => `
            <article class="room-card">
                <h4>Oda ${temizle(o.oda_no)}</h4>
                <div class="room-meta">
                    <span>${temizle(o.tip_adi)}, ${o.kat}. kat</span>
                    <span>En fazla ${o.kapasite} kişi</span>
                    <strong>Toplam ${para(o.toplam_ucret)}</strong>
                </div>
                <button type="button" class="btn-bosalt" onclick="rezerveEt(${o.oda_id})">Rezerve Et</button>
            </article>`).join("") || `<div class="alert alert-wait">Bu tarihlerde uygun oda yok.</div>`;
    });
}

function rezerveEt(odaId) {
    if (!oturum().token) return modalAc();
    return calistir(async () => {
        const rezervasyon = await api("/rezervasyonlar", "POST", {
            odaId,
            misafirId: personelMi() ? Number(el("ara-misafir").value) : null,
            girisTarihi: el("ara-giris").value,
            cikisTarihi: el("ara-cikis").value,
            kisiSayisi: Number(el("ara-kisi").value),
            kartNo: personelMi() ? null : el("ara-kart").value
        });
        el("ara-kart").value = "";
        await odaAra();
        await (personelMi() ? resepsiyonYukle() : benimYukle());
        mesajYaz(`Rezervasyon oluşturuldu: ${rezervasyon.durum}`);
    });
}

async function benimYukle() {
    const [rezervasyonlar, konaklamalar] = await Promise.all([api("/rezervasyonlar/benim"), api("/konaklamalar/benim")]);
    const girisYapilan = konaklamalar.map(k => k.rezervasyon.id);
    el("benim-rezervasyonlar").innerHTML = tablo(["Oda", "Giriş", "Çıkış", "Kişi", "Durum", ""],
        rezervasyonlar.map(r => [temizle(r.oda.odaNo), tarih(r.girisTarihi), tarih(r.cikisTarihi), r.kisiSayisi, rozet(r.durum),
            ["BEKLEMEDE", "ONAYLI"].includes(r.durum) && !girisYapilan.includes(r.id) ? `<button class="btn-danger" onclick="rezervasyonIptal(${r.id})">İptal Et</button>` : ""]),
        "Henüz rezervasyonun yok.");
    el("benim-konaklamalar").innerHTML = tablo(["Oda", "Giriş", "Çıkış"],
        konaklamalar.map(k => [temizle(k.rezervasyon.oda.odaNo), saat(k.gercekGirisSaati), k.gercekCikisSaati ? saat(k.gercekCikisSaati) : "Devam ediyor"]),
        "Henüz konaklaman yok.");
}

function rezervasyonIptal(id) {
    if (!confirm("Rezervasyon iptal edilsin mi?")) return;
    return calistir(async () => {
        await api(`/rezervasyonlar/${id}/iptal`, "PATCH");
        await (personelMi() ? resepsiyonYukle() : benimYukle());
    }, "Rezervasyon iptal edildi.");
}

function resepsiyonSekme(sekme) {
    resepsiyonAktif = sekme;
    return calistir(resepsiyonYukle);
}

async function resepsiyonYukle() {
    document.querySelectorAll("#resepsiyon-sekmeler .tab-btn").forEach(b => b.classList.toggle("aktif", b.dataset.sekme === resepsiyonAktif));
    el("hesap-kutusu").hidden = true;
    el("resepsiyon-icerik").innerHTML = await resepsiyonEkranlari[resepsiyonAktif]();
}

const resepsiyonEkranlari = {
    async bugun() {
        const liste = await api("/konaklamalar/bugun");
        return tablo(["İşlem", "Misafir", "Telefon", "Oda", "Tarih", "Durum", ""], liste.map(b => {
            let islem = "";
            if (b.hareket === "GIRIS" && !b.konaklama_id && b.durum === "ONAYLI") islem = `<button class="btn-bosalt" onclick="checkIn(${b.rezervasyon_id})">Check-in</button>`;
            if (b.hareket === "GIRIS" && b.durum === "BEKLEMEDE") islem = `<button class="btn-outline" onclick="rezervasyonOnayla(${b.rezervasyon_id})">Onayla</button>`;
            if (b.hareket === "CIKIS" && b.konaklama_id && !b.gercek_cikis_saati) islem = `<button class="btn-bosalt" onclick="resepsiyonSekme('aktif')">Hesaba Git</button>`;
            return [b.hareket === "GIRIS" ? "Giriş" : "Çıkış", `${temizle(b.ad)} ${temizle(b.soyad)}`, temizle(b.telefon), temizle(b.oda_no),
                `${tarih(b.giris_tarihi)} - ${tarih(b.cikis_tarihi)}`, rozet(b.durum), islem];
        }), "Bugün giriş veya çıkış yok.");
    },
    async aktif() {
        const liste = await api("/konaklamalar?aktif=true");
        const secenekler = ekHizmetler.map(h => `<option value="${h.id}">${temizle(h.hizmetAdi)} (${para(h.birimFiyat)})</option>`).join("");
        return tablo(["Misafir", "Oda", "Giriş", "Ek Hizmet", "Çıkış"], liste.map(k => [
            `${temizle(k.rezervasyon.misafir.ad)} ${temizle(k.rezervasyon.misafir.soyad)}`, temizle(k.rezervasyon.oda.odaNo), saat(k.gercekGirisSaati),
            `<div class="actions"><select class="f-input" id="hizmet-${k.id}" aria-label="Ek hizmet">${secenekler}</select>
                <input class="f-input" type="number" id="adet-${k.id}" value="1" min="1" aria-label="Adet" />
                <button class="btn-outline" onclick="hizmetEkle(${k.id})">Ekle</button></div>`,
            `<div class="actions"><button class="btn-outline" onclick="hesapGoster(${k.id})">Hesap</button>
                <select class="f-input" id="odeme-${k.id}" aria-label="Ödeme türü"><option value="KART">Kart</option><option value="NAKIT">Nakit</option></select>
                <button class="btn-danger" onclick="checkOut(${k.id})">Check-out</button></div>`
        ]), "Şu an otelde konaklayan yok.");
    },
    async rezervasyon() {
        const [liste, aktifler] = await Promise.all([api("/rezervasyonlar"), api("/konaklamalar?aktif=true")]);
        const oteldekiler = aktifler.map(k => k.rezervasyon.id);
        const bugun = gunEkle(0);
        return tablo(["No", "Misafir", "Oda", "Giriş", "Çıkış", "Durum", ""], liste.map(r => {
            const butonlar = [];
            if (r.durum === "BEKLEMEDE") butonlar.push(`<button class="btn-outline" onclick="rezervasyonOnayla(${r.id})">Onayla</button>`);
            if (!oteldekiler.includes(r.id)) {
                if (r.durum === "ONAYLI" && r.girisTarihi <= bugun && r.cikisTarihi > bugun) butonlar.push(`<button class="btn-bosalt" onclick="checkIn(${r.id})">Check-in</button>`);
                if (["BEKLEMEDE", "ONAYLI"].includes(r.durum)) butonlar.push(`<button class="btn-danger" onclick="rezervasyonIptal(${r.id})">İptal</button>`);
            }
            return [r.id, `${temizle(r.misafir.ad)} ${temizle(r.misafir.soyad)}`, temizle(r.oda.odaNo), tarih(r.girisTarihi), tarih(r.cikisTarihi), rozet(r.durum), `<div class="actions">${butonlar.join("")}</div>`];
        }));
    },
    async oda() {
        const [liste, personeller] = await Promise.all([api("/odalar/durum-ozeti"), api("/personeller")]);
        const secenekler = personeller.filter(p => p.gorev === "KAT_GOREVLISI").map(p => `<option value="${p.id}">${temizle(p.ad)} ${temizle(p.soyad)}</option>`).join("");
        return tablo(["Oda", "Kat", "Tip", "Durum", "Son Temizlik", ""], liste.map(o => [
            temizle(o.oda_no), o.kat, temizle(o.tip_adi), rozet(o.durum), saat(o.son_temizlik_tarihi),
            o.durum === "TEMIZLENIYOR" ? `<div class="actions"><select class="f-input" id="temizlik-${o.oda_id}" aria-label="Kat görevlisi">${secenekler}</select>
                <button class="btn-bosalt" onclick="temizlikBitir(${o.oda_id})">Temizlendi</button></div>` : ""
        ]));
    }
};

const checkIn = id => calistir(async () => {
    await api(`/konaklamalar/check-in?rezervasyonId=${id}`, "POST");
    await resepsiyonYukle();
}, "Check-in yapıldı, oda DOLU durumuna geçti.");

const rezervasyonOnayla = id => calistir(async () => {
    await api(`/rezervasyonlar/${id}/onayla`, "PATCH");
    await resepsiyonYukle();
}, "Rezervasyon onaylandı.");

const hizmetEkle = id => calistir(async () => {
    await api("/konaklama-hizmetleri", "POST", { konaklama: { id }, ekHizmet: { id: Number(el(`hizmet-${id}`).value) }, adet: Number(el(`adet-${id}`).value) });
    await hesapGoster(id);
}, "Ek hizmet hesaba eklendi.");

const hesapGoster = id => calistir(async () => {
    const t = await api(`/konaklamalar/${id}/tutar`);
    el("hesap-kutusu").hidden = false;
    el("hesap-kutusu").textContent = `Konaklama ${id}: oda ${para(t.oda_tutari)}, ek hizmet ${para(t.hizmet_tutari)}, toplam ${para(t.toplam_tutar)}, ödenen ${para(t.odenen)}`;
});

const checkOut = id => calistir(async () => {
    const t = await api(`/konaklamalar/${id}/tutar`);
    if (!confirm(`Kalan ${para(Math.max(t.toplam_tutar - t.odenen, 0))} tahsil edilip çıkış yapılsın mı?`)) return;
    const sonuc = await api(`/konaklamalar/${id}/check-out?odemeTuru=${el(`odeme-${id}`).value}`, "POST");
    await resepsiyonYukle();
    mesajYaz(`Check-out tamamlandı. Alınan ödeme: ${para(sonuc.alinan_odeme)}`);
});

const temizlikBitir = id => calistir(async () => {
    await api("/temizlik-kayitlari", "POST", { oda: { id }, personel: { id: Number(el(`temizlik-${id}`).value) }, durum: "TAMAMLANDI" });
    await resepsiyonYukle();
}, "Temizlik kaydedildi, oda BOS durumuna geçti.");

const tipSecenekleri = () => odaTipleri.map(t => [t.id, t.tipAdi]);
const yonetimTanimlari = {
    "odalar": { baslik: "Odalar", alanlar: [
        { ad: "odaNo", etiket: "Oda No" }, { ad: "kat", etiket: "Kat", tur: "number" },
        { ad: "odaTipi", etiket: "Oda Tipi", secenek: tipSecenekleri, iliski: "tipAdi" },
        { ad: "durum", etiket: "Durum", secenek: () => ["BOS", "DOLU", "TEMIZLENIYOR", "BAKIMDA"].map(d => [d, d]) }] },
    "oda-tipleri": { baslik: "Oda Tipleri", alanlar: [
        { ad: "tipAdi", etiket: "Tip Adı" }, { ad: "kapasite", etiket: "Kapasite", tur: "number" },
        { ad: "aciklama", etiket: "Açıklama", bosOlabilir: true }, { ad: "temelFiyat", etiket: "Temel Fiyat", tur: "number", para: true }] },
    "sezon-fiyatlari": { baslik: "Sezon Fiyatları", alanlar: [
        { ad: "odaTipi", etiket: "Oda Tipi", secenek: tipSecenekleri, iliski: "tipAdi" },
        { ad: "baslangic", etiket: "Başlangıç", tur: "date" }, { ad: "bitis", etiket: "Bitiş", tur: "date" },
        { ad: "gecelikFiyat", etiket: "Gecelik Fiyat", tur: "number", para: true }] },
    "ek-hizmetler": { baslik: "Ek Hizmetler", alanlar: [
        { ad: "hizmetAdi", etiket: "Hizmet Adı" }, { ad: "birimFiyat", etiket: "Birim Fiyat", tur: "number", para: true }] },
    "personeller": { baslik: "Personel", alanlar: [
        { ad: "ad", etiket: "Ad" }, { ad: "soyad", etiket: "Soyad" },
        { ad: "gorev", etiket: "Görev", secenek: () => ["RESEPSIYON", "KAT_GOREVLISI", "YONETICI"].map(g => [g, g]) },
        { ad: "telefon", etiket: "Telefon", bosOlabilir: true }, { ad: "iseGirisTarihi", etiket: "İşe Giriş", tur: "date" }] }
};

function yonetimSekme(sekme) {
    yonetimAktif = sekme;
    el("yonetim-sekmeler").innerHTML = Object.entries(yonetimTanimlari)
        .map(([k, t]) => `<button type="button" class="tab-btn ${k === sekme ? "aktif" : ""}" onclick="yonetimSekme('${k}')">${t.baslik}</button>`).join("");
    return calistir(yonetimYukle);
}

async function yonetimYukle() {
    const { alanlar } = yonetimTanimlari[yonetimAktif];
    yonetimKayitlari = await api("/" + yonetimAktif);
    formuDoldur();
    el("yonetim-liste").innerHTML = tablo([...alanlar.map(a => a.etiket), ""], yonetimKayitlari.map(k => [
        ...alanlar.map(a => a.iliski ? temizle(k[a.ad]?.[a.iliski]) : a.para ? para(k[a.ad]) : a.tur === "date" ? tarih(k[a.ad]) : a.ad === "durum" ? rozet(k.durum) : temizle(k[a.ad])),
        `<div class="actions"><button class="btn-outline" onclick="formuDoldur(${k.id})">Düzenle</button>
            ${yonetimAktif === "personeller" && k.gorev !== "KAT_GOREVLISI" ? `<button class="btn-outline" onclick="hesapAc(${k.id})">Hesap Aç</button>` : ""}
            <button class="btn-danger" onclick="kayitSil(${k.id})">Sil</button></div>`
    ]));
}

function formuDoldur(id = null) {
    duzenlenenId = id;
    const kayit = yonetimKayitlari.find(k => k.id === id) || {};
    el("yonetim-form").innerHTML = yonetimTanimlari[yonetimAktif].alanlar.map(a => {
        const deger = a.iliski ? kayit[a.ad]?.id : kayit[a.ad];
        const girdi = a.secenek
            ? `<select class="f-input" name="${a.ad}">${a.secenek().map(([d, m]) => `<option value="${temizle(d)}" ${d === deger ? "selected" : ""}>${temizle(m)}</option>`).join("")}</select>`
            : `<input class="f-input" name="${a.ad}" type="${a.tur || "text"}" ${a.para ? 'step="0.01"' : ""} value="${deger == null ? "" : temizle(deger)}" ${a.bosOlabilir ? "" : "required"} />`;
        return `<label class="f-label">${a.etiket} ${girdi}</label>`;
    }).join("") + `<button type="submit" class="btn-primary">${id ? "Güncelle" : "Ekle"}</button>`
        + (id ? `<button type="button" class="btn-outline" onclick="formuDoldur()">Vazgeç</button>` : "");
    if (id) el("yonetim-form").scrollIntoView({ behavior: "smooth", block: "center" });
}

function kayitKaydet(olay) {
    olay.preventDefault();
    const form = Object.fromEntries(new FormData(olay.target));
    yonetimTanimlari[yonetimAktif].alanlar.filter(a => a.iliski).forEach(a => form[a.ad] = { id: Number(form[a.ad]) });
    return calistir(async () => {
        await api(`/${yonetimAktif}${duzenlenenId ? "/" + duzenlenenId : ""}`, duzenlenenId ? "PUT" : "POST", form);
        if (yonetimAktif === "oda-tipleri") await tipleriYukle();
        if (yonetimAktif === "ek-hizmetler") ekHizmetler = await api("/ek-hizmetler");
        await yonetimYukle();
        await resepsiyonYukle();
    }, "Kayıt kaydedildi.");
}

function kayitSil(id) {
    if (!confirm("Kayıt silinsin mi?")) return;
    return calistir(async () => {
        await api(`/${yonetimAktif}/${id}`, "DELETE");
        if (yonetimAktif === "oda-tipleri") await tipleriYukle();
        await yonetimYukle();
    }, "Kayıt silindi.");
}

function hesapAc(personelId) {
    const kullaniciAdi = prompt("Kullanıcı adı:");
    const sifre = kullaniciAdi && prompt("Şifre:");
    if (!sifre) return;
    return calistir(() => api("/auth/personel-hesabi", "POST", { personelId, kullaniciAdi, sifre }), "Personel hesabı açıldı.");
}

function raporGetir(olay) {
    olay.preventDefault();
    return calistir(async () => {
        const [yil, ay] = el("rapor-ay").value.split("-").map(Number);
        const satirlar = await api(`/raporlar/aylik?yil=${yil}&ay=${ay}`);
        el("rapor-icerik").innerHTML = tablo(["Oda Tipi", "Oda Sayısı", "Satılan Gece", "Doluluk", "Gelir"],
            satirlar.map(s => [temizle(s.tip_adi), s.oda_sayisi, s.satilan_gece, `%${s.doluluk_orani ?? 0}`, para(s.gelir)]))
            + `<div class="grafik"><strong>Doluluk oranı</strong>${satirlar.map(s => `
                <div class="grafik-satir"><span>${temizle(s.tip_adi)}</span>
                    <div class="grafik-yol"><div class="grafik-bar" style="width:${Math.min(s.doluluk_orani || 0, 100)}%"></div></div>
                    <span>%${s.doluluk_orani ?? 0}, ${para(s.gelir)}</span></div>`).join("")}</div>`;
    });
}

const logGetir = () => calistir(async () => {
    const liste = await api("/raporlar/islem-log");
    el("rapor-icerik").innerHTML = tablo(["Tarih", "Kullanıcı", "Tablo", "Kayıt", "İşlem", "Eski", "Yeni"],
        liste.map(l => [saat(l.islem_tarihi), temizle(l.kullanici_adi), temizle(l.tablo_adi), l.kayit_id, temizle(l.islem_turu),
            `<div class="log-deger">${temizle(l.eski_deger)}</div>`, `<div class="log-deger">${temizle(l.yeni_deger)}</div>`]));
});

document.addEventListener("DOMContentLoaded", () => {
    el("ara-giris").value = gunEkle(1);
    el("ara-cikis").value = gunEkle(3);
    el("ara-giris").min = gunEkle(0);
    el("rapor-ay").value = gunEkle(0).slice(0, 7);
    ekraniKur();
});
