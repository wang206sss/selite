const express = require('express');
const path = require('path');
const app = express();
const port = 3000;

// 静态文件服务
app.use(express.static(__dirname));

// 路由配置
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'index.html'));
});

app.get('/products', (req, res) => {
    res.sendFile(path.join(__dirname, 'products.html'));
});

app.get('/about', (req, res) => {
    res.sendFile(path.join(__dirname, 'about.html'));
});

app.get('/contact', (req, res) => {
    res.sendFile(path.join(__dirname, 'contact.html'));
});

app.get('/login', (req, res) => {
    res.sendFile(path.join(__dirname, 'login.html'));
});

app.get('/register', (req, res) => {
    res.sendFile(path.join(__dirname, 'register.html'));
});

app.get('/company-profile', (req, res) => {
    res.sendFile(path.join(__dirname, 'company-profile.html'));
});

app.get('/yishujia', (req, res) => {
    res.sendFile(path.join(__dirname, 'yishujia.html'));
});

app.get('/saxophone-product', (req, res) => {
    res.sendFile(path.join(__dirname, 'saxophone-product.html'));
});

app.get('/saxophone_artists', (req, res) => {
    res.sendFile(path.join(__dirname, 'saxophone_artists.html'));
});

app.get('/artists-collection', (req, res) => {
    res.sendFile(path.join(__dirname, 'artists-collection.html'));
});

app.get('/news', (req, res) => {
    res.sendFile(path.join(__dirname, 'news.html'));
});

app.get('/news-detail', (req, res) => {
    res.sendFile(path.join(__dirname, 'news-detail.html'));
});

app.get('/authentication', (req, res) => {
    res.sendFile(path.join(__dirname, 'authentication.html'));
});

app.get('/executive-detail', (req, res) => {
    res.sendFile(path.join(__dirname, 'executive-detail.html'));
});

app.get('/search', (req, res) => {
    res.sendFile(path.join(__dirname, 'search.html'));
});

app.get('/contactbk', (req, res) => {
    res.sendFile(path.join(__dirname, 'contactbk.html'));
});

// 启动服务器
app.listen(port, () => {
    console.log(`前端服务器运行在 http://localhost:${port}`);
    console.log(`静态文件目录: ${__dirname}`);
}); 