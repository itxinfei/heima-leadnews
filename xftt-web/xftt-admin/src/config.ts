/**
 * 文件服务器地址：wm_news.images 等字段存的是文件 ID，前端展示需拼此前缀。
 * 默认内网地址，部署时用 VITE_FILE_SERVER_URL 覆盖（如 https://s3.example.com/xftt/）。
 */
export const FILE_SERVER_URL = import.meta.env.VITE_FILE_SERVER_URL || 'http://192.168.20.88:9000/xftt/'
