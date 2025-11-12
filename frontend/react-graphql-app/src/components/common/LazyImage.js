import React, { useState, useRef, useEffect } from 'react';
import { Image, Spin } from 'antd';

/**
 * Lazy Loading Image Component
 * Only loads image when it enters viewport
 * Reduces initial page load time
 */
const LazyImage = ({ src, alt, placeholder, ...props }) => {
  const [imageSrc, setImageSrc] = useState(placeholder || '');
  const [imageRef, setImageRef] = useState();
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let observer;
    let didCancel = false;

    if (imageRef && imageSrc !== src) {
      if (IntersectionObserver) {
        observer = new IntersectionObserver(
          (entries) => {
            entries.forEach((entry) => {
              if (
                !didCancel &&
                (entry.intersectionRatio > 0 || entry.isIntersecting)
              ) {
                  setImageSrc(src);
                  setLoading(false);
                  observer.unobserve(imageRef);
              }
            });
          },
          {
            threshold: 0.01,
            rootMargin: '75px',
          }
        );
        observer.observe(imageRef);
      } else {
        // Fallback for older browsers
        setImageSrc(src);
        setLoading(false);
      }
    }

    return () => {
      didCancel = true;
      if (observer && observer.unobserve) {
        observer.unobserve(imageRef);
      }
    };
  }, [imageRef, imageSrc, src]);

  return (
    <div ref={setImageRef} style={{ position: 'relative' }}>
      {loading && (
        <div style={{
          position: 'absolute',
          top: '50%',
          left: '50%',
          transform: 'translate(-50%, -50%)'
        }}>
          <Spin />
        </div>
      )}
      <Image
        src={imageSrc}
        alt={alt}
        style={{ opacity: loading ? 0.5 : 1 }}
        {...props}
      />
    </div>
  );
};

export default LazyImage;

