import React, { useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';

// Trang công khai /privacy: chính sách quyền riêng tư (cũng là chính sách gửi cho nhà cung cấp dịch vụ email).
export default function PrivacyPolicy() {
    const { t } = useTranslation('privacy');
    const sections = t('sections', { returnObjects: true });

    useEffect(() => {
        const previous = document.title;
        document.title = t('metaTitle');
        return () => { document.title = previous; };
    }, [t]);

    return (
        <div className="bg-background min-h-screen font-body-md text-on-surface px-5 py-12">
            <main className="max-w-3xl mx-auto">
                <Link to="/" className="text-primary font-semibold">{t('back')}</Link>
                <h1 className="mt-6 font-headline-lg text-headline-lg font-bold">{t('title')}</h1>
                <p className="mt-2 text-sm text-on-surface-variant">{t('updated')}</p>
                <p className="mt-6 leading-relaxed">{t('intro')}</p>
                {Array.isArray(sections) && sections.map((s) => (
                    <section key={s.h} className="mt-8">
                        <h2 className="font-headline-md text-headline-md font-bold">{s.h}</h2>
                        {(s.p || []).map((para) => (
                            <p key={para} className="mt-3 leading-relaxed">{para}</p>
                        ))}
                        {s.list && (
                            <ul className="mt-3 list-disc pl-6 space-y-2 leading-relaxed">
                                {s.list.map((item) => <li key={item}>{item}</li>)}
                            </ul>
                        )}
                    </section>
                ))}
            </main>
        </div>
    );
}
