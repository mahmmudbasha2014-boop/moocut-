package com.mahmoud.sawti;

import de.sciss.jump3r.mp3.BitStream;
import de.sciss.jump3r.mp3.Encoder;
import de.sciss.jump3r.mp3.GainAnalysis;
import de.sciss.jump3r.mp3.ID3Tag;
import de.sciss.jump3r.mp3.Lame;
import de.sciss.jump3r.mp3.LameGlobalFlags;
import de.sciss.jump3r.mp3.MPEGMode;
import de.sciss.jump3r.mp3.Presets;
import de.sciss.jump3r.mp3.PsyModel;
import de.sciss.jump3r.mp3.Quantize;
import de.sciss.jump3r.mp3.QuantizePVT;
import de.sciss.jump3r.mp3.Reservoir;
import de.sciss.jump3r.mp3.Takehiro;
import de.sciss.jump3r.mp3.VBRTag;
import de.sciss.jump3r.mp3.VbrMode;
import de.sciss.jump3r.mp3.Version;
import de.sciss.jump3r.mpg.MPGLib;

public final class Mp3Exporter {

    public static byte[] encode(short[] pcm, int rate, int kbps) throws Exception {
        Lame lame = new Lame();
        GainAnalysis ga = new GainAnalysis();
        BitStream bs = new BitStream();
        Presets presets = new Presets();
        QuantizePVT qupvt = new QuantizePVT();
        Quantize quant = new Quantize();
        VBRTag vbr = new VBRTag();
        Version ver = new Version();
        ID3Tag id3 = new ID3Tag();
        MPGLib mpg = new MPGLib();
        Reservoir rv = new Reservoir();
        Takehiro tak = new Takehiro();
        PsyModel psy = new PsyModel();
        Encoder enc = new Encoder();

        lame.setModules(ga, bs, presets, qupvt, quant, vbr, ver, id3, mpg);
        bs.setModules(ga, mpg, ver, vbr);
        id3.setModules(bs, ver);
        presets.setModules(lame);
        enc.setModules(bs, psy, qupvt, vbr);
        lame.enc = enc;
        quant.setModules(bs, rv, qupvt, tak);
        qupvt.setModules(tak, rv, psy);
        rv.setModules(bs);
        tak.setModules(qupvt);
        vbr.setModules(lame, bs, ver);

        LameGlobalFlags g = lame.lame_init();
        g.num_channels = 1;
        g.in_samplerate = rate;
        g.brate = kbps;
        g.mode = MPEGMode.MONO;
        g.quality = 5;
        g.VBR = VbrMode.vbr_off;
        g.bWriteVbrTag = false;
        g.write_id3tag_automatic = false;
        int rc = lame.lame_init_params(g);
        if (rc < 0) throw new Exception("mp3 init failed " + rc);

        int block = 1152 * 8;
        byte[] out = new byte[(int) (1.25 * pcm.length) + 40000];
        int pos = 0;
        int[] left = new int[block];
        for (int i = 0; i < pcm.length; i += block) {
            int n = Math.min(block, pcm.length - i);
            for (int j = 0; j < n; j++) left[j] = pcm[i + j];
            int w = lame.lame_encode_buffer_int(g, left, left, n, out, pos, out.length - pos);
            if (w < 0) throw new Exception("mp3 encode error " + w);
            pos += w;
        }
        int w = lame.lame_encode_flush(g, out, pos, out.length - pos);
        if (w > 0) pos += w;
        lame.lame_close(g);
        byte[] res = new byte[pos];
        System.arraycopy(out, 0, res, 0, pos);
        return res;
    }
}
