package com.mnt.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mnt.controller.MonitorController;

public class CmdUtil {
	
	private static final Logger log = LoggerFactory.getLogger(CmdUtil.class);

    public static String cmdExecute(String path, String ptn) {
        Process process = null;

        StringBuffer successOutput = new StringBuffer();
        StringBuffer errorOutput = new StringBuffer();

        BufferedReader successBufferReader = null;
        BufferedReader errorBufferReader = null;

        String msg;
        String result = "N";
        String output;

        boolean isWindows = isWindows();
        
        // 실제 검사 대상(파일 풀경로)
        String target = (path == null ? "" : path) + (ptn == null ? "" : ptn);

        try {
            List<String> cmdList = new ArrayList<String>();

            if (isWindows) {
            	String winPath = "D:" + path.replace("/", "\\");
                // ---- Windows: cmd
                cmdList.add("cmd.exe");
                cmdList.add("/c");
                cmdList.add("cd /d \"" + winPath + "\" && dir /a:-d \"" + ptn + "\"");	//C드라이브면 cd /c
            } else {
                // ---- Linux/macOS: /bin/sh + stat ----
                cmdList.add("/bin/sh");
                cmdList.add("-c");
                // stat --printf="%n %z" /path/file
                // 공백 대비 따옴표로 감쌈
                cmdList.add("stat --printf=\"%n %z\" \"" + target + "\"");
            }

            String[] array = cmdList.toArray(new String[0]);
            process = Runtime.getRuntime().exec(array);

            Charset cs = isWindows ? Charset.forName(getWindowsCharset()) : Charset.forName("UTF-8");

            successBufferReader = new BufferedReader(new InputStreamReader(process.getInputStream(), cs));
            while ((msg = successBufferReader.readLine()) != null) {
                successOutput.append(msg).append('\n');
            }

            errorBufferReader = new BufferedReader(new InputStreamReader(process.getErrorStream(), cs));
            while ((msg = errorBufferReader.readLine()) != null) {
                errorOutput.append(msg).append('\n');
            }

            process.waitFor();

            // 우선순위: 에러 출력이 있으면 에러로 판단
            if (errorOutput.length() > 0) {
                output = errorOutput.toString();
            } else {
                output = successOutput.toString();
            }

            // ---- 존재 여부 판정 ----
            // Windows dir: 정상 출력에 파일명이 찍힘 / 없으면 "File Not Found" 또는 에러스트림에 메시지
            // Linux stat: 정상 출력에 파일 경로가 포함 / 없으면 "cannot stat" 등
            if (!isWindows) {
                // Linux/macOS
                if (output.contains(target) && !output.toLowerCase().contains("cannot")) {
                    result = "Y";
                }
            } else {
                // Windows
                String outLower = output.toLowerCase();
                if (!outLower.contains("file not found")
                        && !outLower.contains("cannot find")
                        && !outLower.contains("지정된 파일을 찾을 수 없습니다")
                        && output.contains(ptn == null ? "" : ptn)) {
                    result = "Y";
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (process != null) process.destroy();
                if (successBufferReader != null) successBufferReader.close();
                if (errorBufferReader != null) errorBufferReader.close();
            } catch (IOException ignore) {}
        }

        return result;
    }

    private static boolean isWindows() {
        String os = System.getProperty("os.name");
        return os != null && os.toLowerCase().contains("win");
    }

    /**
     * Windows 콘솔 기본 인코딩은 환경에 따라 다름.
     * - 한국어 윈도우: 보통 MS949(CP949)
     * - 영문: Cp1252 등
     *
     * 여기서는 한국어 환경을 우선으로 두고,
     * 필요하면 application 설정으로 빼는 걸 추천.
     */
    private static String getWindowsCharset() {
        // 한국어 환경이면 MS949가 안전한 편
        return "MS949";
    }

    // (선택) PowerShell LiteralPath 쓸 때 작은따옴표 이스케이프 필요
    @SuppressWarnings("unused")
    private static String escapePs(String s) {
        if (s == null) return "";
        return s.replace("'", "''");
    }
}
