package com.obana.smsforwarder;

import android.util.Log;
import java.util.Properties;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class MailSender {
    private static final String TAG = "MailSender";
    private static final int MAX_RETRY = 3;

    // SMTP服务器配置
    private String smtpHost;
    private int smtpPort;
    private String username;
    private String password;
    private boolean useSSL;
    private String from;

    public MailSender(String smtpHost, int smtpPort, String username, String password, boolean useSSL) {
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.username = username;
        this.password = password;
        this.useSSL = useSSL;
    }
    public MailSender() {
        this.smtpHost = "smtp.163.com";
        this.smtpPort = 465;
        this.username = "xx@163.com";
        this.password = "xxxx.";
        this.useSSL = true;
        this.from = "xx@163.com";
    }


    /**
     * 发送邮件
     * @param recipient 收件人邮箱
     * @param subject 邮件主题
     * @param body 邮件正文
     * @return 发送是否成功
     */
    public boolean sendMail(String recipient, String subject, String body) {
        int retry = 0;
        do  {
            try {

                // 配置SMTP属性
                Properties props = new Properties();
                props.put("mail.smtp.host", smtpHost);
                props.put("mail.smtp.port", String.valueOf(smtpPort));
                props.put("mail.smtp.auth", "true");

                if (useSSL) {
                    props.put("mail.smtp.ssl.enable", "true");
                } else {
                    props.put("mail.smtp.starttls.enable", "true");
                }

                // 创建会话
                Session session = Session.getInstance(props, new javax.mail.Authenticator() {
                    protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
                        return new javax.mail.PasswordAuthentication(username, password);
                    }
                });

                // 创建邮件消息
                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(from));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
                message.setSubject(subject);
                message.setText(body);

                // 发送邮件
                Transport.send(message);
                Log.d(TAG, "邮件发送成功");
                return true;

            } catch(MessagingException e){
                Log.e(TAG, "邮件发送失败: " + e.getMessage());
                retry++;
            }
        } while (retry < MAX_RETRY);
        return false;
    }

}
