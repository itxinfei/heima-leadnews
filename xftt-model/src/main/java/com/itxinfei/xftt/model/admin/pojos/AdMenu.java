package com.itxinfei.xftt.model.admin.pojos;

import com.itxinfei.xftt.model.annotation.IdEncrypt;
import lombok.Data;

import java.util.Date;

@Data
public class AdMenu {
    private Integer id;
    private String name;
    private String code;
    /** 父菜单 id 同样按密文传输，反序列化时自动解密 */
    @IdEncrypt
    private Integer parentId;
    private Date createdTime;

}