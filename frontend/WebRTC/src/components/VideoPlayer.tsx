import React, { useRef, useEffect } from 'react';

export const VideoPlayer = ({ videoTrack, audioTrack, uid, isLocal = false }) => {
  const videoRef = useRef(null);

  useEffect(() => {
    if (videoTrack && videoRef.current) {
      videoTrack.play(videoRef.current);
    }

    return () => {
      if (videoTrack) {
        videoTrack.stop();
      }
    };
  }, [videoTrack]);

  useEffect(() => {
    if (audioTrack) {
      audioTrack.play();
    }

    return () => {
      if (audioTrack) {
        audioTrack.stop();
      }
    };
  }, [audioTrack]);

  return (
    <div className="relative w-full h-full bg-slate-900 rounded-xl overflow-hidden">
      {videoTrack ? (
        <div ref={videoRef} className="w-full h-full" />
      ) : (
        <div className="w-full h-full flex items-center justify-center">
          <div className="w-20 h-20 bg-gradient-to-br from-rose-500 to-purple-500 rounded-full flex items-center justify-center text-3xl font-bold text-white">
            {uid ? uid.toString()[0] : '?'}
          </div>
        </div>
      )}
      {isLocal && (
        <div className="absolute top-3 left-3 bg-rose-600 text-white px-3 py-1 rounded-full text-xs font-semibold">
          You
        </div>
      )}
    </div>
  );
};