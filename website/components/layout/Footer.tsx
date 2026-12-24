'use client';

import Image from 'next/image';
import Link from 'next/link';
import { APP_STORE_URL, GOOGLE_PLAY_URL } from '@/lib/store-links';
import React from 'react';
import { PageTypes } from '@/@types/page-types';
import { useTranslation } from '@/app/i18n/client';
import Translation from '@/components/Translation';

function Footer(props: PageTypes['params']) {
  const { lng } = props;

  const { t } = useTranslation(lng);

  const currentYear = new Date().getFullYear();

  return (
    <footer className="relative pt-8 md:pt-14 pb-4 md:pb-10 mt-4 xl:mt-0">
      <div className="absolute inset-0 bottom-0">
        <Image
          src="/images/desktop/FooterDeskopShape.svg"
          alt="wave"
          fill={true}
          className="object-cover hidden md:block"
        />
        <Image
          src="/images/tablet-v/FooterTVerticalShape.svg"
          alt="wave"
          fill={true}
          className="object-cover block md:hidden object-[0_65px]"
        />
      </div>
      <div className="absolute w-full h-[80px] bottom-0">
        <Image
          src="/images/desktop/FooterPawsDividerDeskop.svg"
          alt="wave"
          fill={true}
          className="object-cover"
        />
      </div>
      <div className="hidden md:block absolute left-0 bottom-10 w-[23%] max-w-[360px] h-[180px] lg:h-[220px]">
        <Image
          src="/images/mobile/FooterDogQR.png"
          alt="dog lying on the grass"
          fill={true}
          className="object-contain object-left-bottom"
        />
      </div>
      <div className="relative lg:container mx-auto px-4 md:grid grid-cols-[1fr_1.4fr_1fr] items-center gap-6 md:px-8 lg:px-16">
        {/* Keeps the logo centered: the dog sits at the screen edge */}
        <div className="hidden md:block" />
        <div className="relative w-full">
          <div className="relative w-full max-w-[170px] md:max-w-[220px] mx-auto aspect-video">
            <Image
              src="/images/desktop/DoNogi_Logo_Horizontal.svg"
              alt="logo footer"
              fill={true}
              className="object-contain"
            />
          </div>
          <div className="w-full flex flex-row items-center justify-center gap-3 mt-4">
            <Link
              href={APP_STORE_URL}
              className="relative w-full max-w-[150px] lg:max-w-[180px] aspect-[3/1]"
            >
              <Image
                src="/images/app-store.png"
                alt="app store badge"
                fill={true}
                className="object-contain"
              />
            </Link>
            <Link
              href={GOOGLE_PLAY_URL}
              className="relative w-full max-w-[150px] lg:max-w-[180px] aspect-[3/1]"
            >
              <Image
                src="/images/google-play.png"
                alt="google play badge"
                fill={true}
                className="object-contain"
              />
            </Link>
          </div>
          <span className="hidden md:block text-center mt-4 text-sm text-brown">
            © {currentYear}{' '}
            <a
              href="https://be-dev.pl"
              target="_blank"
              rel="noopener noreferrer"
              className="font-bold underline"
            >
              Be-Dev
            </a>
            , {t('footer_section.all_rights_reserved')}
          </span>
        </div>
        <div className="w-full flex flex-col justify-center mt-5 md:mt-0">
          <h3 className="text-center leading-[180%] mx-auto tracking-[3px] xl:tracking-[6px] text-brown text-sm xl:text-base">
            <Translation text="footer_section.follow_us" locales={lng} />
          </h3>
          <div className="flex flex-row justify-center items-start gap-8 lg:gap-10 mt-3 md:mt-5 mx-auto">
            <a
              target="_blank"
              href="https://www.facebook.com/donogiapp"
              rel="noopener noreferrer"
              className="text-center text-brown text-sm flex flex-col items-center gap-2"
            >
              <div className="w-[30px] lg:w-[48px] relative aspect-square group">
                <Image
                  src="/images/social-media/FacebookActiveFalse.svg"
                  alt="facebook"
                  fill={true}
                  className="object-contain group-hover:opacity-0 transition-all duration-200"
                />
                <Image
                  src="/images/social-media/FacebookActiveTrue.svg"
                  alt="facebook"
                  fill={true}
                  className="object-contain opacity-0 group-hover:opacity-100 transition-all duration-200 scale-[1.45]"
                />
              </div>
              <span className="whitespace-nowrap">Do Nogi</span>
            </a>
            <a
              target="_blank"
              href="https://www.instagram.com/donogi.app"
              rel="noopener noreferrer"
              className="text-center text-brown text-sm flex flex-col items-center gap-2"
            >
              <div className="w-[30px] lg:w-[48px] relative aspect-square group">
                <Image
                  src="/images/social-media/InstagramActiveFalse.svg"
                  alt="instagram"
                  fill={true}
                  className="object-contain group-hover:opacity-0 transition-all duration-200"
                />
                <Image
                  src="/images/social-media/InstagramActiveTrue.svg"
                  alt="instagram"
                  fill={true}
                  className="object-contain opacity-0 group-hover:opacity-100 transition-all duration-200 scale-[1.45]"
                />
              </div>
              <span>@donogi.app</span>
            </a>
          </div>
          <div className="block md:hidden relative -ml-4 w-[220px] h-[140px] mt-4">
            <Image
              src="/images/mobile/FooterDogQR.png"
              alt="dog lying on the grass"
              fill={true}
              className="object-contain object-left-bottom"
            />
          </div>
          <span className="block md:hidden text-center text-sm text-brown mt-3 mb-10">
            © {currentYear}{' '}
            <a
              href="https://be-dev.pl"
              target="_blank"
              rel="noopener noreferrer"
              className="font-bold underline"
            >
              Be-Dev
            </a>
            ,
            <br />
            {t('footer_section.all_rights_reserved')}
          </span>
        </div>
      </div>
    </footer>
  );
}

export default Footer;
