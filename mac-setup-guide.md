# 新 Mac 开发环境配置指南

## 1. 系统基础设置

打开终端（Terminal.app），后续所有操作都在终端中执行。

### 1.1 安装 Xcode Command Line Tools

```bash
xcode-select --install
```

弹出窗口点击"安装"，等待完成。这会安装 git、make、clang 等基础编译工具，是后续所有东西的前置依赖。

---

## 2. 安装 Homebrew

```bash
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
```

安装完成后，将 brew 加入 PATH（Apple Silicon Mac）：

```bash
echo 'eval "$(/opt/homebrew/bin/brew shellenv)"' >> ~/.zprofile
eval "$(/opt/homebrew/bin/brew shellenv)"
```

验证：

```bash
brew --version
```

---

## 3. 安装 Go

```bash
brew install go
```

验证：

```bash
go version
```

### 3.1 配置环境变量

编辑 `~/.zshrc`，添加：

```bash
export GOPATH=$HOME/go
export PATH=$PATH:$GOPATH/bin
```

生效：

```bash
source ~/.zshrc
```

### 3.2 设置 Go 代理

如果没有加速器，使用国内代理：

```bash
go env -w GOPROXY=https://goproxy.cn,direct
```

如果有加速器，保持默认即可，不用设置 GOPROXY。

公司私有仓库（无论有没有加速器都要设）：

```bash
go env -w GOPRIVATE=*.baidu.com
```

### 3.3 验证

```bash
mkdir -p ~/go/src/hello && cd ~/go/src/hello
go mod init hello
cat <<'EOF' > main.go
package main

import "fmt"

func main() {
    fmt.Println("Hello, Baidu!")
}
EOF
go run main.go
```

---

## 4. 安装 Python

```bash
brew install python@3.12
```

验证：

```bash
python3 --version
pip3 --version
```

### 4.1 配置 pip 源

如果没有加速器，使用国内镜像：

```bash
mkdir -p ~/.pip
cat <<'EOF' > ~/.pip/pip.conf
[global]
index-url = https://pypi.tuna.tsinghua.edu.cn/simple
trusted-host = pypi.tuna.tsinghua.edu.cn
EOF
```

如果有加速器，跳过这步，直接用官方 PyPI 即可。

### 4.2 安装虚拟环境管理

```bash
pip3 install virtualenv
```

使用方式：

```bash
python3 -m venv .venv
source .venv/bin/activate
```

---

## 5. 安装 Node.js

```bash
brew install node
```

验证：

```bash
node --version
npm --version
```

### 5.1 配置 npm 镜像

如果没有加速器，使用国内镜像：

```bash
npm config set registry https://registry.npmmirror.com
```

如果有加速器，跳过这步，直接用官方 registry 即可。

验证镜像配置：

```bash
npm config get registry
```

---

## 6. 安装 Claude Code

Claude Code 是 Anthropic 官方的 AI 编程助手 CLI 工具。

```bash
npm install -g @anthropic-ai/claude-code
```

因为第 2 步已将 `/opt/homebrew/bin` 加入 PATH，而 npm 全局安装的命令也放在该目录下，所以无需额外配置环境变量，装完即可使用。

验证：

```bash
claude --version
```

首次运行：

```bash
claude
```

首次启动会引导你完成登录认证（OAuth 或 API Key），登录后会自动生成 `~/.claude.json` 配置文件。

---

## 7. 常用开发工具

```bash
# 编辑器
brew install --cask visual-studio-code

# 终端（比自带的好用）
brew install --cask iterm2

# 实用工具
brew install curl wget jq tree htop

# Docker
brew install --cask docker

# 数据库客户端（按需装）
brew install mysql-client redis
```

---

## 8. Git 配置

```bash
git config --global user.name "你的名字"
git config --global user.email "你的邮箱@baidu.com"
git config --global core.autocrlf input
git config --global init.defaultBranch main
```

### 6.1 生成 SSH Key

```bash
ssh-keygen -t ed25519 -C "你的邮箱@baidu.com"
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_ed25519
```

复制公钥，添加到公司 Git 平台：

```bash
pbcopy < ~/.ssh/id_ed25519.pub
```

---

## 9. Go 开发增强

```bash
# Language Server（VS Code 需要）
go install golang.org/x/tools/gopls@latest

# Lint 工具
go install github.com/golangci/golangci-lint/cmd/golangci-lint@latest

# 调试器
go install github.com/go-delve/delve/cmd/dlv@latest
```

VS Code 装好 Go 扩展后，打开 .go 文件会自动提示装剩余工具，全点确认就行。

---

## 10. Python 开发增强

```bash
pip3 install black ruff mypy ipython
```

- **black** — 代码格式化
- **ruff** — 超快 linter
- **mypy** — 类型检查
- **ipython** — 增强交互式 Python

---

## 11. Homebrew 日常维护

```bash
# 更新 brew 及所有包
brew update && brew upgrade

# 查看已安装的包
brew list

# 清理旧版本缓存
brew cleanup

# 检查问题
brew doctor
```

---

## 快速检查清单

| 步骤 | 验证命令 | 预期输出 |
|------|---------|---------|
| Homebrew | `brew --version` | Homebrew 4.x.x |
| Go | `go version` | go1.22+ |
| Python | `python3 --version` | Python 3.12.x |
| Node.js | `node --version` | v22.x.x |
| Claude Code | `claude --version` | 版本号正常输出 |
| Git | `git --version` | git version 2.x.x |
| SSH Key | `ls ~/.ssh/id_ed25519.pub` | 文件存在 |

---

祝入职顺利！
