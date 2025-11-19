package com.sky.job.notify.domain;

public class WebHookData{
    private String msgtype="text";
    private Text text;
    private WebHookData(String content){
        this.text= new Text(content);
    }

    public String getMsgtype() {
        return msgtype;
    }

    public void setMsgtype(String msgtype) {
        this.msgtype = msgtype;
    }

    public Text getText() {
        return text;
    }

    public void setText(Text text) {
        this.text = text;
    }

    public static WebHookData getInstance(String content){
        return new WebHookData(content);
    }
    public static class Text{
        private String content;
        private Text(String content){
            this.content = content;
        }
        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }
}
