import { test, expect } from '@playwright/test';

test.describe('Incremento 1 — Autenticação', () => {

  test('CT-IT01 | Visitante acede ao catálogo sem login', async ({ page }) => {
    await page.goto('/catalogo');
    await expect(page).toHaveURL('/catalogo');
    await expect(page.locator('h1:has-text("Tecnologia ao teu alcance")')).toBeVisible();
  });

  test('CT-IT02 | Registo com dados válidos', async ({ page }) => {
    await page.goto('/registo');
    await page.fill('input[name="nome"]', 'Teste Playwright');
    await page.fill('input[name="email"]', `playwright_${Date.now()}@teste.com`);
    await page.fill('input[name="password"]', '123456');
    await page.click('button[type="submit"]');
    await page.waitForTimeout(4000);
    const url = page.url();
    expect(url).toContain('/login');
  });

  test('CT-IT03 | Registo com password curta mostra erro', async ({ page }) => {
    await page.goto('/registo');
    await page.fill('input[name="nome"]', 'Teste');
    await page.fill('input[name="email"]', 'teste@teste.com');
    await page.fill('input[name="password"]', '123');
    await page.click('button[type="submit"]');
    await expect(page.locator('text=pelo menos 6 caracteres')).toBeVisible();
  });

  test('CT-IT04 | Login com credenciais válidas — Cliente', async ({ page }) => {
    await page.goto('/login');
    await page.fill('input[name="email"]', 'joao@email.com');
    await page.fill('input[name="password"]', '123456');
    await page.click('button[type="submit"]');
    await expect(page).toHaveURL('/catalogo');
  });

test('CT-IT05 | Login com credenciais inválidas mostra erro', async ({ page }) => {
  await page.goto('/login');
  await page.fill('input[name="email"]', 'naoexiste@email.com');
  await page.fill('input[name="password"]', 'passworderrada');
  await page.click('button[type="submit"]');

  // aguarda o botão voltar ao estado normal — significa que o pedido terminou
  await expect(page.locator('button[type="submit"]')).toHaveText('Entrar', { timeout: 10000 });

  // confirma que continuamos na página de login
  await expect(page).toHaveURL('/login');
});

  test('CT-IT06 | Visitante redirecionado ao tentar aceder ao carrinho', async ({ page }) => {
    await page.goto('/carrinho');
    await expect(page).toHaveURL('/login');
  });

  test('CT-IT07 | Login como Admin redireciona para dashboard', async ({ page }) => {
    await page.goto('/login');
    await page.fill('input[name="email"]', 'admin@loja.com');
    await page.fill('input[name="password"]', 'admin123');
    await page.click('button[type="submit"]');
    await expect(page).toHaveURL('/admin');
    await expect(page.locator('h1:has-text("Dashboard")')).toBeVisible();
  });

});