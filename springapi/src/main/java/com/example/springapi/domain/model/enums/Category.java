package com.example.springapi.domain.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Category {

    ANAYASA_HUKUKU("Anayasa Hukuku"),
    IDARE_HUKUKU("İdare Hukuku"),
    CEZA_HUKUKU("Ceza Hukuku"),
    VERGI_HUKUKU("Vergi Hukuku"),
    INFAZ_HUKUKU("İnfaz Hukuku"),
    CEZA_MUHAKEMESI_HUKUKU("Ceza Muhakemesi Hukuku"),
    YARGILAMA_USUL_HUKUKU("Yargılama / Usul Hukuku"),
    DEVLETLER_GENEL_HUKUKU("Devletler Genel (Uluslararası Kamu) Hukuku"),
    INSAN_HAKLARI_HUKUKU("İnsan Hakları Hukuku"),
    KAMU_IHALE_HUKUKU("Kamu İhale Hukuku"),
    GOC_VE_YABANCILAR_HUKUKU("Göç ve Yabancılar Hukuku"),
    MEDENI_HUKUK("Medeni Hukuk"),
    KISILER_HUKUKU("Kişiler Hukuku"),
    AILE_HUKUKU("Aile Hukuku"),
    MIRAS_HUKUKU("Miras Hukuku"),
    ESYA_HUKUKU("Eşya Hukuku"),
    BORCLAR_HUKUKU("Borçlar Hukuku"),
    TICARET_HUKUKU("Ticaret Hukuku"),
    SIRKETLER_HUKUKU("Şirketler Hukuku"),
    DENIZ_TICARET_HUKUKU("Deniz Ticaret Hukuku"),
    SIGORTA_HUKUKU("Sigorta Hukuku"),
    KIYMETLI_EVRAK_HUKUKU("Kıymetli Evrak Hukuku"),
    TASIMA_HUKUKU("Taşıma Hukuku"),
    IS_HUKUKU("İş Hukuku"),
    SOSYAL_GUVENLIK_HUKUKU("Sosyal Güvenlik Hukuku"),
    TUKETICI_HUKUKU("Tüketici Hukuku"),
    BANKACILIK_VE_FINANS_HUKUKU("Bankacılık ve Finans Hukuku"),
    FIKRI_VE_SINAI_MULKIYET_HUKUKU("Fikri ve Sınai Mülkiyet Hukuku"),
    MARKA_HUKUKU("Marka Hukuku"),
    PATENT_HUKUKU("Patent Hukuku"),
    TELIF_HUKUKU("Telif Hukuku"),
    BILISIM_HUKUKU("Bilişim Hukuku"),
    KVKK_VERI_KORUMA_HUKUKU("KVKK / Veri Koruma Hukuku"),
    SAGLIK_HUKUKU("Sağlık Hukuku"),
    SPOR_HUKUKU("Spor Hukuku"),
    ENERJI_HUKUKU("Enerji Hukuku"),
    GAYRIMENKUL_HUKUKU("Gayrimenkul Hukuku"),
    KIRA_HUKUKU("Kira Hukuku"),
    ICRA_VE_IFLAS_HUKUKU("İcra ve İflas Hukuku"),
    CEVRE_HUKUKU("Çevre Hukuku"),
    BANKACILIK_HUKUKU("Bankacılık Hukuku");

    private final String displayName;
}
