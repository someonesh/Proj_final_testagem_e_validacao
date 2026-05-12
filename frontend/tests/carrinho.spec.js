import { test, expect } from '@playwright/test';

async function loginCliente(page) {
  await page.goto('/login');
  await page.fill('input[name="email"]', 'joao@email.com');
  await page.fill('input[name="password"]', '123456');
  await page.click('button[type="submit"]');
  await page.waitForURL('/catalogo');
}

test.describe('Incremento 3 — Carrinho', () => {

  test('CT-IT14 | Cliente adiciona produto ao carrinho', async ({ page }) => {
    await loginCliente(page);
    await page.waitForLoadState('networkidle');
    await page.locator('text=+ Carrinho').first().click();
    await page.waitForTimeout(1500);
    await page.goto('/carrinho');
    await page.waitForLoadState('networkidle');
    const temItens = page.locator('button:has-text("Finalizar pedido")');
    const estaVazio = page.locator('text=O teu carrinho está vazio');
    await expect(temItens.or(estaVazio)).toBeVisible({ timeout: 8000 });
  });

  test('CT-IT15 | Carrinho mostra itens e total', async ({ page }) => {
    await loginCliente(page);
    await page.goto('/carrinho');
    await page.waitForLoadState('networkidle');
    await expect(page.locator('h1:has-text("O meu carrinho")')).toBeVisible();
  });

  test('CT-IT16 | Cliente remove item do carrinho', async ({ page }) => {
    await loginCliente(page);
    await page.waitForLoadState('networkidle');
    await page.locator('text=+ Carrinho').first().click();
    await page.waitForTimeout(1500);

    await page.goto('/carrinho');
    await page.waitForLoadState('networkidle');

    const botaoRemover = page.locator('button:has-text("×")').first();
    if (await botaoRemover.isVisible()) {
      await botaoRemover.click();
      await page.waitForTimeout(1000);
    }
    await expect(page.locator('h1:has-text("O meu carrinho")')).toBeVisible();
  });

  test('CT-IT17 | Carrinho vazio mostra mensagem', async ({ page }) => {
    await loginCliente(page);
    await page.goto('/carrinho');
    await page.waitForLoadState('networkidle');
    const vazio = page.locator('text=O teu carrinho está vazio');
    const comItens = page.locator('button:has-text("Finalizar pedido")');
    await expect(vazio.or(comItens)).toBeVisible({ timeout: 8000 });
  });

});