// 坦克大战游戏 - 核心游戏逻辑
class TankBattle {
    constructor() {
        this.canvas = document.getElementById('gameCanvas');
        this.ctx = this.canvas.getContext('2d');
        this.gameState = 'start'; // start, playing, paused, gameOver
        this.score = 0;
        this.lives = 3;
        this.level = 1;
        
        // 游戏对象
        this.player = null;
        this.enemies = [];
        this.bullets = [];
        this.enemyBullets = [];
        this.explosions = [];
        this.powerUps = [];
        
        // 游戏设置
        this.gameSpeed = 1;
        this.enemySpawnTimer = 0;
        this.enemySpawnInterval = 3000; // 3秒生成一个敌人
        
        // 输入控制
        this.keys = {};
        this.lastShotTime = 0;
        this.shootCooldown = 300; // 射击冷却时间
        
        this.init();
    }
    
    init() {
        this.setupEventListeners();
        this.createPlayer();
        this.gameLoop();
    }
    
    setupEventListeners() {
        // 键盘事件
        document.addEventListener('keydown', (e) => {
            this.keys[e.code] = true;
            
            if (e.code === 'Space') {
                e.preventDefault();
                this.shoot();
            }
            
            if (e.code === 'KeyP') {
                this.togglePause();
            }
        });
        
        document.addEventListener('keyup', (e) => {
            this.keys[e.code] = false;
        });
        
        // 按钮事件
        document.getElementById('startBtn').addEventListener('click', () => {
            this.startGame();
        });
        
        document.getElementById('restartBtn').addEventListener('click', () => {
            this.restartGame();
        });
    }
    
    createPlayer() {
        this.player = {
            x: this.canvas.width / 2,
            y: this.canvas.height - 60,
            width: 40,
            height: 40,
            speed: 4,
            direction: 0, // 0: 上, 1: 右, 2: 下, 3: 左
            health: 100,
            maxHealth: 100,
            color: '#4ecdc4'
        };
    }
    
    startGame() {
        this.gameState = 'playing';
        this.score = 0;
        this.lives = 3;
        this.level = 1;
        this.enemies = [];
        this.bullets = [];
        this.enemyBullets = [];
        this.explosions = [];
        this.powerUps = [];
        this.enemySpawnTimer = 0;
        
        this.createPlayer();
        this.updateUI();
        this.hideOverlay();
    }
    
    restartGame() {
        this.startGame();
    }
    
    togglePause() {
        if (this.gameState === 'playing') {
            this.gameState = 'paused';
            this.showPauseScreen();
        } else if (this.gameState === 'paused') {
            this.gameState = 'playing';
            this.hideOverlay();
        }
    }
    
    hideOverlay() {
        document.getElementById('gameOverlay').style.display = 'none';
    }
    
    showPauseScreen() {
        document.getElementById('gameOverlay').style.display = 'flex';
        document.getElementById('startScreen').style.display = 'none';
        document.getElementById('gameOverScreen').style.display = 'none';
        document.getElementById('pauseScreen').style.display = 'block';
    }
    
    showGameOverScreen() {
        document.getElementById('gameOverlay').style.display = 'flex';
        document.getElementById('startScreen').style.display = 'none';
        document.getElementById('gameOverScreen').style.display = 'block';
        document.getElementById('pauseScreen').style.display = 'none';
        document.getElementById('finalScore').textContent = this.score;
    }
    
    update() {
        if (this.gameState !== 'playing') return;
        
        this.updatePlayer();
        this.updateEnemies();
        this.updateBullets();
        this.updateExplosions();
        this.updatePowerUps();
        this.checkCollisions();
        this.spawnEnemies();
        this.updateUI();
    }
    
    updatePlayer() {
        // 移动控制
        if (this.keys['KeyW'] || this.keys['ArrowUp']) {
            this.player.y = Math.max(0, this.player.y - this.player.speed);
            this.player.direction = 0;
        }
        if (this.keys['KeyS'] || this.keys['ArrowDown']) {
            this.player.y = Math.min(this.canvas.height - this.player.height, this.player.y + this.player.speed);
            this.player.direction = 2;
        }
        if (this.keys['KeyA'] || this.keys['ArrowLeft']) {
            this.player.x = Math.max(0, this.player.x - this.player.speed);
            this.player.direction = 3;
        }
        if (this.keys['KeyD'] || this.keys['ArrowRight']) {
            this.player.x = Math.min(this.canvas.width - this.player.width, this.player.x + this.player.speed);
            this.player.direction = 1;
        }
    }
    
    shoot() {
        if (this.gameState !== 'playing') return;
        
        const currentTime = Date.now();
        if (currentTime - this.lastShotTime < this.shootCooldown) return;
        
        this.lastShotTime = currentTime;
        
        const bullet = {
            x: this.player.x + this.player.width / 2,
            y: this.player.y + this.player.height / 2,
            direction: this.player.direction,
            speed: 8,
            width: 6,
            height: 6,
            color: '#ff6b6b',
            owner: 'player'
        };
        
        this.bullets.push(bullet);
    }
    
    updateEnemies() {
        this.enemies.forEach((enemy, index) => {
            // 简单AI：随机移动和射击
            if (Math.random() < 0.02) {
                enemy.direction = Math.floor(Math.random() * 4);
            }
            
            // 移动
            switch (enemy.direction) {
                case 0: enemy.y = Math.max(0, enemy.y - enemy.speed); break;
                case 1: enemy.x = Math.min(this.canvas.width - enemy.width, enemy.x + enemy.speed); break;
                case 2: enemy.y = Math.min(this.canvas.height - enemy.height, enemy.y + enemy.speed); break;
                case 3: enemy.x = Math.max(0, enemy.x - enemy.speed); break;
            }
            
            // 随机射击
            if (Math.random() < 0.01) {
                this.enemyShoot(enemy);
            }
            
            // 边界反弹
            if (enemy.x <= 0 || enemy.x >= this.canvas.width - enemy.width) {
                enemy.direction = enemy.direction === 1 ? 3 : 1;
            }
            if (enemy.y <= 0 || enemy.y >= this.canvas.height - enemy.height) {
                enemy.direction = enemy.direction === 0 ? 2 : 0;
            }
        });
    }
    
    enemyShoot(enemy) {
        const bullet = {
            x: enemy.x + enemy.width / 2,
            y: enemy.y + enemy.height / 2,
            direction: enemy.direction,
            speed: 4,
            width: 6,
            height: 6,
            color: '#ff8e53',
            owner: 'enemy'
        };
        
        this.enemyBullets.push(bullet);
    }
    
    updateBullets() {
        // 玩家子弹
        this.bullets = this.bullets.filter(bullet => {
            this.moveBullet(bullet);
            return bullet.x > 0 && bullet.x < this.canvas.width && 
                   bullet.y > 0 && bullet.y < this.canvas.height;
        });
        
        // 敌人子弹
        this.enemyBullets = this.enemyBullets.filter(bullet => {
            this.moveBullet(bullet);
            return bullet.x > 0 && bullet.x < this.canvas.width && 
                   bullet.y > 0 && bullet.y < this.canvas.height;
        });
    }
    
    moveBullet(bullet) {
        switch (bullet.direction) {
            case 0: bullet.y -= bullet.speed; break;
            case 1: bullet.x += bullet.speed; break;
            case 2: bullet.y += bullet.speed; break;
            case 3: bullet.x -= bullet.speed; break;
        }
    }
    
    updateExplosions() {
        this.explosions = this.explosions.filter(explosion => {
            explosion.life--;
            explosion.size += 2;
            return explosion.life > 0;
        });
    }
    
    updatePowerUps() {
        this.powerUps = this.powerUps.filter(powerUp => {
            powerUp.life--;
            return powerUp.life > 0;
        });
    }
    
    spawnEnemies() {
        this.enemySpawnTimer += 16; // 假设60FPS
        
        if (this.enemySpawnTimer >= this.enemySpawnInterval) {
            this.enemySpawnTimer = 0;
            
            if (this.enemies.length < 5 + this.level) {
                this.createEnemy();
            }
        }
    }
    
    createEnemy() {
        const enemy = {
            x: Math.random() * (this.canvas.width - 30),
            y: Math.random() * (this.canvas.height / 2),
            width: 30,
            height: 30,
            speed: 2 + Math.random(),
            direction: Math.floor(Math.random() * 4),
            health: 50,
            maxHealth: 50,
            color: '#ff8e53',
            lastShot: 0
        };
        
        this.enemies.push(enemy);
    }
    
    checkCollisions() {
        // 玩家子弹击中敌人
        this.bullets.forEach((bullet, bulletIndex) => {
            this.enemies.forEach((enemy, enemyIndex) => {
                if (this.isColliding(bullet, enemy)) {
                    this.createExplosion(enemy.x + enemy.width / 2, enemy.y + enemy.height / 2);
                    this.bullets.splice(bulletIndex, 1);
                    this.enemies.splice(enemyIndex, 1);
                    this.score += 100;
                    
                    // 随机掉落道具
                    if (Math.random() < 0.3) {
                        this.createPowerUp(enemy.x, enemy.y);
                    }
                }
            });
        });
        
        // 敌人子弹击中玩家
        this.enemyBullets.forEach((bullet, bulletIndex) => {
            if (this.isColliding(bullet, this.player)) {
                this.createExplosion(this.player.x + this.player.width / 2, this.player.y + this.player.height / 2);
                this.enemyBullets.splice(bulletIndex, 1);
                this.player.health -= 25;
                
                if (this.player.health <= 0) {
                    this.lives--;
                    this.player.health = this.player.maxHealth;
                    
                    if (this.lives <= 0) {
                        this.gameState = 'gameOver';
                        this.showGameOverScreen();
                    }
                }
            }
        });
        
        // 玩家与敌人碰撞
        this.enemies.forEach((enemy, enemyIndex) => {
            if (this.isColliding(this.player, enemy)) {
                this.createExplosion(enemy.x + enemy.width / 2, enemy.y + enemy.height / 2);
                this.enemies.splice(enemyIndex, 1);
                this.player.health -= 20;
                this.score += 50;
            }
        });
        
        // 玩家拾取道具
        this.powerUps.forEach((powerUp, powerUpIndex) => {
            if (this.isColliding(this.player, powerUp)) {
                this.powerUps.splice(powerUpIndex, 1);
                this.applyPowerUp(powerUp.type);
            }
        });
    }
    
    isColliding(obj1, obj2) {
        return obj1.x < obj2.x + obj2.width &&
               obj1.x + obj1.width > obj2.x &&
               obj1.y < obj2.y + obj2.height &&
               obj1.y + obj1.height > obj2.y;
    }
    
    createExplosion(x, y) {
        this.explosions.push({
            x: x,
            y: y,
            size: 10,
            life: 20,
            color: '#ff6b6b'
        });
    }
    
    createPowerUp(x, y) {
        const types = ['health', 'speed', 'damage'];
        const powerUp = {
            x: x,
            y: y,
            width: 20,
            height: 20,
            type: types[Math.floor(Math.random() * types.length)],
            life: 300,
            color: '#4ecdc4'
        };
        
        this.powerUps.push(powerUp);
    }
    
    applyPowerUp(type) {
        switch (type) {
            case 'health':
                this.player.health = Math.min(this.player.maxHealth, this.player.health + 25);
                break;
            case 'speed':
                this.player.speed = Math.min(8, this.player.speed + 1);
                break;
            case 'damage':
                this.shootCooldown = Math.max(100, this.shootCooldown - 50);
                break;
        }
    }
    
    updateUI() {
        document.getElementById('score').textContent = this.score;
        document.getElementById('lives').textContent = this.lives;
        document.getElementById('level').textContent = this.level;
    }
    
    render() {
        // 清空画布
        this.ctx.fillStyle = '#2c3e50';
        this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);
        
        // 绘制网格背景
        this.drawGrid();
        
        // 绘制游戏对象
        this.drawPlayer();
        this.drawEnemies();
        this.drawBullets();
        this.drawExplosions();
        this.drawPowerUps();
        this.drawHUD();
    }
    
    drawGrid() {
        this.ctx.strokeStyle = 'rgba(255, 255, 255, 0.1)';
        this.ctx.lineWidth = 1;
        
        for (let x = 0; x < this.canvas.width; x += 40) {
            this.ctx.beginPath();
            this.ctx.moveTo(x, 0);
            this.ctx.lineTo(x, this.canvas.height);
            this.ctx.stroke();
        }
        
        for (let y = 0; y < this.canvas.height; y += 40) {
            this.ctx.beginPath();
            this.ctx.moveTo(0, y);
            this.ctx.lineTo(this.canvas.width, y);
            this.ctx.stroke();
        }
    }
    
    drawPlayer() {
        this.ctx.fillStyle = this.player.color;
        this.ctx.fillRect(this.player.x, this.player.y, this.player.width, this.player.height);
        
        // 绘制坦克方向指示器
        this.ctx.fillStyle = '#ffffff';
        const centerX = this.player.x + this.player.width / 2;
        const centerY = this.player.y + this.player.height / 2;
        
        switch (this.player.direction) {
            case 0: // 上
                this.ctx.fillRect(centerX - 2, this.player.y, 4, 8);
                break;
            case 1: // 右
                this.ctx.fillRect(this.player.x + this.player.width - 8, centerY - 2, 8, 4);
                break;
            case 2: // 下
                this.ctx.fillRect(centerX - 2, this.player.y + this.player.height - 8, 4, 8);
                break;
            case 3: // 左
                this.ctx.fillRect(this.player.x, centerY - 2, 8, 4);
                break;
        }
        
        // 绘制生命值条
        this.drawHealthBar(this.player.x, this.player.y - 10, this.player.width, this.player.health, this.player.maxHealth);
    }
    
    drawEnemies() {
        this.enemies.forEach(enemy => {
            this.ctx.fillStyle = enemy.color;
            this.ctx.fillRect(enemy.x, enemy.y, enemy.width, enemy.height);
            
            // 绘制坦克方向指示器
            this.ctx.fillStyle = '#ffffff';
            const centerX = enemy.x + enemy.width / 2;
            const centerY = enemy.y + enemy.height / 2;
            
            switch (enemy.direction) {
                case 0:
                    this.ctx.fillRect(centerX - 2, enemy.y, 4, 6);
                    break;
                case 1:
                    this.ctx.fillRect(enemy.x + enemy.width - 6, centerY - 2, 6, 4);
                    break;
                case 2:
                    this.ctx.fillRect(centerX - 2, enemy.y + enemy.height - 6, 4, 6);
                    break;
                case 3:
                    this.ctx.fillRect(enemy.x, centerY - 2, 6, 4);
                    break;
            }
            
            // 绘制生命值条
            this.drawHealthBar(enemy.x, enemy.y - 8, enemy.width, enemy.health, enemy.maxHealth);
        });
    }
    
    drawBullets() {
        this.bullets.forEach(bullet => {
            this.ctx.fillStyle = bullet.color;
            this.ctx.fillRect(bullet.x - bullet.width / 2, bullet.y - bullet.height / 2, bullet.width, bullet.height);
        });
        
        this.enemyBullets.forEach(bullet => {
            this.ctx.fillStyle = bullet.color;
            this.ctx.fillRect(bullet.x - bullet.width / 2, bullet.y - bullet.height / 2, bullet.width, bullet.height);
        });
    }
    
    drawExplosions() {
        this.explosions.forEach(explosion => {
            this.ctx.save();
            this.ctx.globalAlpha = explosion.life / 20;
            this.ctx.fillStyle = explosion.color;
            this.ctx.beginPath();
            this.ctx.arc(explosion.x, explosion.y, explosion.size, 0, Math.PI * 2);
            this.ctx.fill();
            this.ctx.restore();
        });
    }
    
    drawPowerUps() {
        this.powerUps.forEach(powerUp => {
            this.ctx.fillStyle = powerUp.color;
            this.ctx.fillRect(powerUp.x, powerUp.y, powerUp.width, powerUp.height);
            
            // 绘制道具图标
            this.ctx.fillStyle = '#ffffff';
            this.ctx.font = '12px Arial';
            this.ctx.textAlign = 'center';
            
            let icon = '?';
            switch (powerUp.type) {
                case 'health': icon = '♥'; break;
                case 'speed': icon = '⚡'; break;
                case 'damage': icon = '⚔'; break;
            }
            
            this.ctx.fillText(icon, powerUp.x + powerUp.width / 2, powerUp.y + powerUp.height / 2 + 4);
        });
    }
    
    drawHealthBar(x, y, width, health, maxHealth) {
        const barWidth = width;
        const barHeight = 4;
        const healthPercent = health / maxHealth;
        
        // 背景
        this.ctx.fillStyle = 'rgba(255, 0, 0, 0.3)';
        this.ctx.fillRect(x, y, barWidth, barHeight);
        
        // 生命值
        this.ctx.fillStyle = healthPercent > 0.5 ? '#4ecdc4' : healthPercent > 0.25 ? '#ff8e53' : '#ff6b6b';
        this.ctx.fillRect(x, y, barWidth * healthPercent, barHeight);
    }
    
    drawHUD() {
        // 绘制玩家生命值
        this.ctx.fillStyle = 'rgba(0, 0, 0, 0.5)';
        this.ctx.fillRect(10, 10, 200, 30);
        
        this.ctx.fillStyle = '#ffffff';
        this.ctx.font = '14px Arial';
        this.ctx.fillText(`生命值: ${this.player.health}/${this.player.maxHealth}`, 15, 30);
    }
    
    gameLoop() {
        this.update();
        this.render();
        requestAnimationFrame(() => this.gameLoop());
    }
}

// 启动游戏
document.addEventListener('DOMContentLoaded', () => {
    new TankBattle();
});
