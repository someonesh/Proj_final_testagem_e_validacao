import { test, expect } from '@playwright/test';

async function loginCliente(page) {
  await page.goto('/login');
  await page.fill('input[name="email"]', 'joao@email.com');
  await page.fill('input[name="password"]', '123456');
  await page.click('button[type="submit"]');
  await page.waitForURL('/catalogo');
}

async function loginAdmin(page) {
  await page.goto('/login');
  await page.fill('input[name="email"]', 'admin@loja.com');
  await page.fill('input[name="password"]', 'admin123');
  await page.click('button[type="submit"]');
  await page.waitForURL('/admin');
}

test.describe('Incremento 2 — Produtos', () => {

  test('CT-IT08 | Catálogo mostra produtos sem login', async ({ page }) => {
    await page.goto('/catalogo');
    await page.waitForLoadState('networkidle');
    const cards = page.locator('.rounded-2xl.border.border-slate-200');
    await expect(cards.first()).toBeVisible();
  });

  test('CT-IT09 | Filtro por nome funciona', async ({ page }) => {
    await page.goto('/catalogo');
    await page.waitForLoadState('networkidle');
    await page.fill('input[name="nome"]', 'MacBook');
    await page.click('button[type="submit"]');
    await page.waitForTimeout(2000);
    const resultados = await page.locator('h3').count();
    expect(resultados).toBeGreaterThan(0);
    const textos = await page.locator('h3').allTextContents();
    const temMacBook = textos.some(t => t.toLowerCase().includes('macbook'));
    expect(temMacBook).toBeTruthy();
  });

  test('CT-IT10 | Detalhe de produto abre corretamente', async ({ page }) => {
    await page.goto('/catalogo');
    await page.waitForLoadState('networkidle');
    await page.locator('text=Ver detalhes').first().click();
    await expect(page.url()).toContain('/catalogo/');
  });

  test('CT-IT11 | Admin acede à gestão de produtos', async ({ page }) => {
    await loginAdmin(page);
    await page.goto('/admin/produtos');
    await page.waitForLoadState('networkidle');
    await expect(page.locator('h1:has-text("Produtos")')).toBeVisible();
    await expect(page.locator('text=Novo produto')).toBeVisible();
  });

  test('CT-IT12 | Admin cria produto novo', async ({ page }) => {
    await loginAdmin(page);
    await page.goto('/admin/produtos/novo');
    await page.fill('input[name="nome"]', 'Produto Playwright Teste');
    await page.fill('input[name="preco"]', '9999');
    await page.fill('input[name="stock"]', '5');
    await page.click('button[type="submit"]');
    await page.waitForURL('/admin/produtos', { timeout: 10000 });
    await page.waitForLoadState('networkidle');
    await expect(page.locator('text=Produto Playwright Teste').first()).toBeVisible({ timeout: 8000 });
  });

  test('CT-IT13 | Cliente não acede a rotas de admin', async ({ page }) => {
    await loginCliente(page);
    await page.goto('/admin/produtos');
    await expect(page).toHaveURL('/catalogo');
  });

});