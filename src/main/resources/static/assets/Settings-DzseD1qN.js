import{as as Ge,at as kt,au as yt,av as Ct,b as Q,c as l,a as w,d as m,aw as Le,ax as zt,ay as _t,az as St,f as K,h as b,aA as Rt,aB as Bt,o as $t,aC as Mt,aD as He,af as Vt,u as qe,l as ze,B as $,aE as Ze,v as S,q as et,aF as tt,a1 as Ke,aG as Tt,x as Ae,aH as Dt,y as ee,aI as ye,aJ as Ce,aK as je,i as We,e as Xe,aL as Fe,r as q,N as jt,aM as Ft,w as Z,aN as Oe,aO as P,Q as L,C as G,aP as Pe,D as o,aQ as Ot,aa as It,aR as Nt,G as k,H as N,I as i,aS as Ht,ah as he,ai as U,P as E,F as At,ae as Pt,a2 as Ut,aT as Et,K as Lt,R as Kt,J as Ie,O as Wt,M as Xt,aU as Yt}from"./index-C_M0tTTn.js";import{N as Jt,a as Ne}from"./Tabs-Cz7wPiOL.js";import"./Add-CNhcf2Tc.js";function Qt(e){const r="rgba(0, 0, 0, .85)",s="0 2px 8px 0 rgba(0, 0, 0, 0.12)",{railColor:v,primaryColor:h,baseColor:p,cardColor:u,modalColor:d,popoverColor:H,borderRadius:T,fontSize:O,opacityDisabled:D}=e;return Object.assign(Object.assign({},kt),{fontSize:O,markFontSize:O,railColor:v,railColorHover:v,fillColor:h,fillColorHover:h,opacityDisabled:D,handleColor:"#FFF",dotColor:u,dotColorModal:d,dotColorPopover:H,handleBoxShadow:"0 1px 4px 0 rgba(0, 0, 0, 0.3), inset 0 0 1px 0 rgba(0, 0, 0, 0.05)",handleBoxShadowHover:"0 1px 4px 0 rgba(0, 0, 0, 0.3), inset 0 0 1px 0 rgba(0, 0, 0, 0.05)",handleBoxShadowActive:"0 1px 4px 0 rgba(0, 0, 0, 0.3), inset 0 0 1px 0 rgba(0, 0, 0, 0.05)",handleBoxShadowFocus:"0 1px 4px 0 rgba(0, 0, 0, 0.3), inset 0 0 1px 0 rgba(0, 0, 0, 0.05)",indicatorColor:r,indicatorBoxShadow:s,indicatorTextColor:p,indicatorBorderRadius:T,dotBorder:`2px solid ${v}`,dotBorderActive:`2px solid ${h}`,dotBoxShadow:""})}const Gt={common:Ge,self:Qt};function qt(e){const{primaryColor:r,opacityDisabled:s,borderRadius:v,textColor3:h}=e;return Object.assign(Object.assign({},yt),{iconColor:h,textColor:"white",loadingColor:r,opacityDisabled:s,railColor:"rgba(0, 0, 0, .14)",railColorActive:r,buttonBoxShadow:"0 1px 4px 0 rgba(0, 0, 0, 0.3), inset 0 0 1px 0 rgba(0, 0, 0, 0.05)",buttonColor:"#FFF",railBorderRadiusSmall:v,railBorderRadiusMedium:v,railBorderRadiusLarge:v,buttonBorderRadiusSmall:v,buttonBorderRadiusMedium:v,buttonBorderRadiusLarge:v,boxShadowFocus:`0 0 0 2px ${Ct(r,{alpha:.2})}`})}const Zt={common:Ge,self:qt},eo=Q([l("slider",`
 display: block;
 padding: calc((var(--n-handle-size) - var(--n-rail-height)) / 2) 0;
 position: relative;
 z-index: 0;
 width: 100%;
 cursor: pointer;
 user-select: none;
 -webkit-user-select: none;
 `,[w("reverse",[l("slider-handles",[l("slider-handle-wrapper",`
 transform: translate(50%, -50%);
 `)]),l("slider-dots",[l("slider-dot",`
 transform: translateX(50%, -50%);
 `)]),w("vertical",[l("slider-handles",[l("slider-handle-wrapper",`
 transform: translate(-50%, -50%);
 `)]),l("slider-marks",[l("slider-mark",`
 transform: translateY(calc(-50% + var(--n-dot-height) / 2));
 `)]),l("slider-dots",[l("slider-dot",`
 transform: translateX(-50%) translateY(0);
 `)])])]),w("vertical",`
 box-sizing: content-box;
 padding: 0 calc((var(--n-handle-size) - var(--n-rail-height)) / 2);
 width: var(--n-rail-width-vertical);
 height: 100%;
 `,[l("slider-handles",`
 top: calc(var(--n-handle-size) / 2);
 right: 0;
 bottom: calc(var(--n-handle-size) / 2);
 left: 0;
 `,[l("slider-handle-wrapper",`
 top: unset;
 left: 50%;
 transform: translate(-50%, 50%);
 `)]),l("slider-rail",`
 height: 100%;
 `,[m("fill",`
 top: unset;
 right: 0;
 bottom: unset;
 left: 0;
 `)]),w("with-mark",`
 width: var(--n-rail-width-vertical);
 margin: 0 32px 0 8px;
 `),l("slider-marks",`
 top: calc(var(--n-handle-size) / 2);
 right: unset;
 bottom: calc(var(--n-handle-size) / 2);
 left: 22px;
 font-size: var(--n-mark-font-size);
 `,[l("slider-mark",`
 transform: translateY(50%);
 white-space: nowrap;
 `)]),l("slider-dots",`
 top: calc(var(--n-handle-size) / 2);
 right: unset;
 bottom: calc(var(--n-handle-size) / 2);
 left: 50%;
 `,[l("slider-dot",`
 transform: translateX(-50%) translateY(50%);
 `)])]),w("disabled",`
 cursor: not-allowed;
 opacity: var(--n-opacity-disabled);
 `,[l("slider-handle",`
 cursor: not-allowed;
 `)]),w("with-mark",`
 width: 100%;
 margin: 8px 0 32px 0;
 `),Q("&:hover",[l("slider-rail",{backgroundColor:"var(--n-rail-color-hover)"},[m("fill",{backgroundColor:"var(--n-fill-color-hover)"})]),l("slider-handle",{boxShadow:"var(--n-handle-box-shadow-hover)"})]),w("active",[l("slider-rail",{backgroundColor:"var(--n-rail-color-hover)"},[m("fill",{backgroundColor:"var(--n-fill-color-hover)"})]),l("slider-handle",{boxShadow:"var(--n-handle-box-shadow-hover)"})]),l("slider-marks",`
 position: absolute;
 top: 18px;
 left: calc(var(--n-handle-size) / 2);
 right: calc(var(--n-handle-size) / 2);
 `,[l("slider-mark",`
 position: absolute;
 transform: translateX(-50%);
 white-space: nowrap;
 `)]),l("slider-rail",`
 width: 100%;
 position: relative;
 height: var(--n-rail-height);
 background-color: var(--n-rail-color);
 transition: background-color .3s var(--n-bezier);
 border-radius: calc(var(--n-rail-height) / 2);
 `,[m("fill",`
 position: absolute;
 top: 0;
 bottom: 0;
 border-radius: calc(var(--n-rail-height) / 2);
 transition: background-color .3s var(--n-bezier);
 background-color: var(--n-fill-color);
 `)]),l("slider-handles",`
 position: absolute;
 top: 0;
 right: calc(var(--n-handle-size) / 2);
 bottom: 0;
 left: calc(var(--n-handle-size) / 2);
 `,[l("slider-handle-wrapper",`
 outline: none;
 position: absolute;
 top: 50%;
 transform: translate(-50%, -50%);
 cursor: pointer;
 display: flex;
 `,[l("slider-handle",`
 height: var(--n-handle-size);
 width: var(--n-handle-size);
 border-radius: 50%;
 overflow: hidden;
 transition: box-shadow .2s var(--n-bezier), background-color .3s var(--n-bezier);
 background-color: var(--n-handle-color);
 box-shadow: var(--n-handle-box-shadow);
 `,[Q("&:hover",`
 box-shadow: var(--n-handle-box-shadow-hover);
 `)]),Q("&:focus",[l("slider-handle",`
 box-shadow: var(--n-handle-box-shadow-focus);
 `,[Q("&:hover",`
 box-shadow: var(--n-handle-box-shadow-active);
 `)])])])]),l("slider-dots",`
 position: absolute;
 top: 50%;
 left: calc(var(--n-handle-size) / 2);
 right: calc(var(--n-handle-size) / 2);
 `,[w("transition-disabled",[l("slider-dot","transition: none;")]),l("slider-dot",`
 transition:
 border-color .3s var(--n-bezier),
 box-shadow .3s var(--n-bezier),
 background-color .3s var(--n-bezier);
 position: absolute;
 transform: translate(-50%, -50%);
 height: var(--n-dot-height);
 width: var(--n-dot-width);
 border-radius: var(--n-dot-border-radius);
 overflow: hidden;
 box-sizing: border-box;
 border: var(--n-dot-border);
 background-color: var(--n-dot-color);
 `,[w("active","border: var(--n-dot-border-active);")])])]),l("slider-handle-indicator",`
 font-size: var(--n-font-size);
 padding: 6px 10px;
 border-radius: var(--n-indicator-border-radius);
 color: var(--n-indicator-text-color);
 background-color: var(--n-indicator-color);
 box-shadow: var(--n-indicator-box-shadow);
 `,[Le()]),l("slider-handle-indicator",`
 font-size: var(--n-font-size);
 padding: 6px 10px;
 border-radius: var(--n-indicator-border-radius);
 color: var(--n-indicator-text-color);
 background-color: var(--n-indicator-color);
 box-shadow: var(--n-indicator-box-shadow);
 `,[w("top",`
 margin-bottom: 12px;
 `),w("right",`
 margin-left: 12px;
 `),w("bottom",`
 margin-top: 12px;
 `),w("left",`
 margin-right: 12px;
 `),Le()]),zt(l("slider",[l("slider-dot","background-color: var(--n-dot-color-modal);")])),_t(l("slider",[l("slider-dot","background-color: var(--n-dot-color-popover);")]))]);function Ye(e){return window.TouchEvent&&e instanceof window.TouchEvent}function Je(){const e=new Map,r=s=>v=>{e.set(s,v)};return St(()=>{e.clear()}),[e,r]}const to=0,oo=Object.assign(Object.assign({},ze.props),{to:He.propTo,defaultValue:{type:[Number,Array],default:0},marks:Object,disabled:{type:Boolean,default:void 0},formatTooltip:Function,keyboard:{type:Boolean,default:!0},min:{type:Number,default:0},max:{type:Number,default:100},step:{type:[Number,String],default:1},range:Boolean,value:[Number,Array],placement:String,showTooltip:{type:Boolean,default:void 0},tooltip:{type:Boolean,default:!0},vertical:Boolean,reverse:Boolean,"onUpdate:value":[Function,Array],onUpdateValue:[Function,Array],onDragstart:[Function],onDragend:[Function]}),no=K({name:"Slider",props:oo,slots:Object,setup(e){const{mergedClsPrefixRef:r,namespaceRef:s,inlineThemeDisabled:v}=qe(e),h=ze("Slider","-slider",eo,Gt,e,r),p=$(null),[u,d]=Je(),[H,T]=Je(),O=$(new Set),D=Ze(e),{mergedDisabledRef:g}=D,j=S(()=>{const{step:t}=e;if(Number(t)<=0||t==="mark")return 0;const n=t.toString();let a=0;return n.includes(".")&&(a=n.length-n.indexOf(".")-1),a}),M=$(e.defaultValue),_e=et(e,"value"),ae=tt(_e,M),R=S(()=>{const{value:t}=ae;return(e.range?t:[t]).map(X)}),ve=S(()=>R.value.length>2),Se=S(()=>e.placement===void 0?e.vertical?"right":"top":e.placement),me=S(()=>{const{marks:t}=e;return t?Object.keys(t).map(Number.parseFloat):null}),B=$(-1),le=$(-1),_=$(-1),f=$(!1),A=$(!1),W=S(()=>{const{vertical:t,reverse:n}=e;return t?n?"top":"bottom":n?"right":"left"}),te=S(()=>{if(ve.value)return;const t=R.value,n=oe(e.range?Math.min(...t):e.min),a=oe(e.range?Math.max(...t):t[0]),{value:c}=W;return e.vertical?{[c]:`${n}%`,height:`${a-n}%`}:{[c]:`${n}%`,width:`${a-n}%`}}),se=S(()=>{const t=[],{marks:n}=e;if(n){const a=R.value.slice();a.sort((z,C)=>z-C);const{value:c}=W,{value:x}=ve,{range:y}=e,I=x?()=>!1:z=>y?z>=a[0]&&z<=a[a.length-1]:z<=a[0];for(const z of Object.keys(n)){const C=Number(z);t.push({active:I(C),key:C,label:n[z],style:{[c]:`${oe(C)}%`}})}}return t});function de(t,n){const a=oe(t),{value:c}=W;return{[c]:`${a}%`,zIndex:n===B.value?1:0}}function be(t){return e.showTooltip||_.value===t||B.value===t&&f.value}function Re(t){return f.value?!(B.value===t&&le.value===t):!0}function Be(t){var n;~t&&(B.value=t,(n=u.get(t))===null||n===void 0||n.focus())}function $e(){H.forEach((t,n)=>{be(n)&&t.syncPosition()})}function F(t){const{"onUpdate:value":n,onUpdateValue:a}=e,{nTriggerFormInput:c,nTriggerFormChange:x}=D;a&&ee(a,t),n&&ee(n,t),M.value=t,c(),x()}function pe(t){const{range:n}=e;if(n){if(Array.isArray(t)){const{value:a}=R;t.join()!==a.join()&&F(t)}}else Array.isArray(t)||R.value[0]!==t&&F(t)}function ce(t,n){if(e.range){const a=R.value.slice();a.splice(n,1,t),pe(a)}else pe(t)}function V(t,n,a){const c=a!==void 0;a||(a=t-n>0?1:-1);const x=me.value||[],{step:y}=e;if(y==="mark"){const C=Y(t,x.concat(n),c?a:void 0);return C?C.value:n}if(y<=0)return n;const{value:I}=j;let z;if(c){const C=Number((n/y).toFixed(I)),J=Math.floor(C),Te=C>J?J:J-1,De=C<J?J:J+1;z=Y(n,[Number((Te*y).toFixed(I)),Number((De*y).toFixed(I)),...x],a)}else{const C=Ve(t);z=Y(t,[...x,C])}return z?X(z.value):n}function X(t){return Math.min(e.max,Math.max(e.min,t))}function oe(t){const{max:n,min:a}=e;return(t-a)/(n-a)*100}function Me(t){const{max:n,min:a}=e;return a+(n-a)*t}function Ve(t){const{step:n,min:a}=e;if(Number(n)<=0||n==="mark")return t;const c=Math.round((t-a)/n)*n+a;return Number(c.toFixed(j.value))}function Y(t,n=me.value,a){if(!(n!=null&&n.length))return null;let c=null,x=-1;for(;++x<n.length;){const y=n[x]-t,I=Math.abs(y);(a===void 0||y*a>0)&&(c===null||I<c.distance)&&(c={index:x,distance:I,value:n[x]})}return c}function ne(t){const n=p.value;if(!n)return;const a=Ye(t)?t.touches[0]:t,c=n.getBoundingClientRect();let x;return e.vertical?x=(c.bottom-a.clientY)/c.height:x=(a.clientX-c.left)/c.width,e.reverse&&(x=1-x),Me(x)}function ue(t){if(g.value||!e.keyboard)return;const{vertical:n,reverse:a}=e;switch(t.key){case"ArrowUp":t.preventDefault(),xe(n&&a?-1:1);break;case"ArrowRight":t.preventDefault(),xe(!n&&a?-1:1);break;case"ArrowDown":t.preventDefault(),xe(n&&a?1:-1);break;case"ArrowLeft":t.preventDefault(),xe(!n&&a?1:-1);break}}function xe(t){const n=B.value;if(n===-1)return;const{step:a}=e,c=R.value[n],x=Number(a)<=0||a==="mark"?c:c+a*t;ce(V(x,c,t>0?1:-1),n)}function ot(t){var n,a;if(g.value||!Ye(t)&&t.button!==to)return;const c=ne(t);if(c===void 0)return;const x=R.value.slice(),y=e.range?(a=(n=Y(c,x))===null||n===void 0?void 0:n.index)!==null&&a!==void 0?a:-1:0;y!==-1&&(t.preventDefault(),Be(y),nt(),ce(V(c,R.value[y]),y))}function nt(){f.value||(f.value=!0,e.onDragstart&&ee(e.onDragstart),ye("touchend",document,ke),ye("mouseup",document,ke),ye("touchmove",document,we),ye("mousemove",document,we))}function ge(){f.value&&(f.value=!1,e.onDragend&&ee(e.onDragend),Ce("touchend",document,ke),Ce("mouseup",document,ke),Ce("touchmove",document,we),Ce("mousemove",document,we))}function we(t){const{value:n}=B;if(!f.value||n===-1){ge();return}const a=ne(t);a!==void 0&&ce(V(a,R.value[n]),n)}function ke(){ge()}function rt(t){B.value=t,g.value||(_.value=t)}function it(t){B.value===t&&(B.value=-1,ge()),_.value===t&&(_.value=-1)}function at(t){_.value=t}function lt(t){_.value===t&&(_.value=-1)}Ke(B,(t,n)=>void je(()=>le.value=n)),Ke(ae,()=>{if(e.marks){if(A.value)return;A.value=!0,je(()=>{A.value=!1})}je($e)}),Tt(()=>{ge()});const Ue=S(()=>{const{self:{markFontSize:t,railColor:n,railColorHover:a,fillColor:c,fillColorHover:x,handleColor:y,opacityDisabled:I,dotColor:z,dotColorModal:C,handleBoxShadow:J,handleBoxShadowHover:Te,handleBoxShadowActive:De,handleBoxShadowFocus:st,dotBorder:dt,dotBoxShadow:ct,railHeight:ut,railWidthVertical:ht,handleSize:ft,dotHeight:vt,dotWidth:mt,dotBorderRadius:bt,fontSize:pt,dotBorderActive:xt,dotColorPopover:gt},common:{cubicBezierEaseInOut:wt}}=h.value;return{"--n-bezier":wt,"--n-dot-border":dt,"--n-dot-border-active":xt,"--n-dot-border-radius":bt,"--n-dot-box-shadow":ct,"--n-dot-color":z,"--n-dot-color-modal":C,"--n-dot-color-popover":gt,"--n-dot-height":vt,"--n-dot-width":mt,"--n-fill-color":c,"--n-fill-color-hover":x,"--n-font-size":pt,"--n-handle-box-shadow":J,"--n-handle-box-shadow-active":De,"--n-handle-box-shadow-focus":st,"--n-handle-box-shadow-hover":Te,"--n-handle-color":y,"--n-handle-size":ft,"--n-opacity-disabled":I,"--n-rail-color":n,"--n-rail-color-hover":a,"--n-rail-height":ut,"--n-rail-width-vertical":ht,"--n-mark-font-size":t}}),re=v?Ae("slider",void 0,Ue,e):void 0,Ee=S(()=>{const{self:{fontSize:t,indicatorColor:n,indicatorBoxShadow:a,indicatorTextColor:c,indicatorBorderRadius:x}}=h.value;return{"--n-font-size":t,"--n-indicator-border-radius":x,"--n-indicator-box-shadow":a,"--n-indicator-color":n,"--n-indicator-text-color":c}}),ie=v?Ae("slider-indicator",void 0,Ee,e):void 0;return{mergedClsPrefix:r,namespace:s,uncontrolledValue:M,mergedValue:ae,mergedDisabled:g,mergedPlacement:Se,isMounted:Dt(),adjustedTo:He(e),dotTransitionDisabled:A,markInfos:se,isShowTooltip:be,shouldKeepTooltipTransition:Re,handleRailRef:p,setHandleRefs:d,setFollowerRefs:T,fillStyle:te,getHandleStyle:de,activeIndex:B,arrifiedValues:R,followerEnabledIndexSet:O,handleRailMouseDown:ot,handleHandleFocus:rt,handleHandleBlur:it,handleHandleMouseEnter:at,handleHandleMouseLeave:lt,handleRailKeyDown:ue,indicatorCssVars:v?void 0:Ee,indicatorThemeClass:ie==null?void 0:ie.themeClass,indicatorOnRender:ie==null?void 0:ie.onRender,cssVars:v?void 0:Ue,themeClass:re==null?void 0:re.themeClass,onRender:re==null?void 0:re.onRender}},render(){var e;const{mergedClsPrefix:r,themeClass:s,formatTooltip:v}=this;return(e=this.onRender)===null||e===void 0||e.call(this),b("div",{class:[`${r}-slider`,s,{[`${r}-slider--disabled`]:this.mergedDisabled,[`${r}-slider--active`]:this.activeIndex!==-1,[`${r}-slider--with-mark`]:this.marks,[`${r}-slider--vertical`]:this.vertical,[`${r}-slider--reverse`]:this.reverse}],style:this.cssVars,onKeydown:this.handleRailKeyDown,onMousedown:this.handleRailMouseDown,onTouchstart:this.handleRailMouseDown},b("div",{class:`${r}-slider-rail`},b("div",{class:`${r}-slider-rail__fill`,style:this.fillStyle}),this.marks?b("div",{class:[`${r}-slider-dots`,this.dotTransitionDisabled&&`${r}-slider-dots--transition-disabled`]},this.markInfos.map(h=>b("div",{key:h.key,class:[`${r}-slider-dot`,{[`${r}-slider-dot--active`]:h.active}],style:h.style}))):null,b("div",{ref:"handleRailRef",class:`${r}-slider-handles`},this.arrifiedValues.map((h,p)=>{const u=this.isShowTooltip(p);return b(Rt,null,{default:()=>[b(Bt,null,{default:()=>b("div",{ref:this.setHandleRefs(p),class:`${r}-slider-handle-wrapper`,tabindex:this.mergedDisabled?-1:0,role:"slider","aria-valuenow":h,"aria-valuemin":this.min,"aria-valuemax":this.max,"aria-orientation":this.vertical?"vertical":"horizontal","aria-disabled":this.disabled,style:this.getHandleStyle(h,p),onFocus:()=>{this.handleHandleFocus(p)},onBlur:()=>{this.handleHandleBlur(p)},onMouseenter:()=>{this.handleHandleMouseEnter(p)},onMouseleave:()=>{this.handleHandleMouseLeave(p)}},$t(this.$slots.thumb,()=>[b("div",{class:`${r}-slider-handle`})]))}),this.tooltip&&b(Mt,{ref:this.setFollowerRefs(p),show:u,to:this.adjustedTo,enabled:this.showTooltip&&!this.range||this.followerEnabledIndexSet.has(p),teleportDisabled:this.adjustedTo===He.tdkey,placement:this.mergedPlacement,containerClass:this.namespace},{default:()=>b(Vt,{name:"fade-in-scale-up-transition",appear:this.isMounted,css:this.shouldKeepTooltipTransition(p),onEnter:()=>{this.followerEnabledIndexSet.add(p)},onAfterLeave:()=>{this.followerEnabledIndexSet.delete(p)}},{default:()=>{var d;return u?((d=this.indicatorOnRender)===null||d===void 0||d.call(this),b("div",{class:[`${r}-slider-handle-indicator`,this.indicatorThemeClass,`${r}-slider-handle-indicator--${this.mergedPlacement}`],style:this.indicatorCssVars},typeof v=="function"?v(h):h)):null}})})]})})),this.marks?b("div",{class:`${r}-slider-marks`},this.markInfos.map(h=>b("div",{key:h.key,class:`${r}-slider-mark`,style:h.style},typeof h.label=="function"?h.label():h.label))):null))}}),ro=l("switch",`
 height: var(--n-height);
 min-width: var(--n-width);
 vertical-align: middle;
 user-select: none;
 -webkit-user-select: none;
 display: inline-flex;
 outline: none;
 justify-content: center;
 align-items: center;
`,[m("children-placeholder",`
 height: var(--n-rail-height);
 display: flex;
 flex-direction: column;
 overflow: hidden;
 pointer-events: none;
 visibility: hidden;
 `),m("rail-placeholder",`
 display: flex;
 flex-wrap: none;
 `),m("button-placeholder",`
 width: calc(1.75 * var(--n-rail-height));
 height: var(--n-rail-height);
 `),l("base-loading",`
 position: absolute;
 top: 50%;
 left: 50%;
 transform: translateX(-50%) translateY(-50%);
 font-size: calc(var(--n-button-width) - 4px);
 color: var(--n-loading-color);
 transition: color .3s var(--n-bezier);
 `,[We({left:"50%",top:"50%",originalTransform:"translateX(-50%) translateY(-50%)"})]),m("checked, unchecked",`
 transition: color .3s var(--n-bezier);
 color: var(--n-text-color);
 box-sizing: border-box;
 position: absolute;
 white-space: nowrap;
 top: 0;
 bottom: 0;
 display: flex;
 align-items: center;
 line-height: 1;
 `),m("checked",`
 right: 0;
 padding-right: calc(1.25 * var(--n-rail-height) - var(--n-offset));
 `),m("unchecked",`
 left: 0;
 justify-content: flex-end;
 padding-left: calc(1.25 * var(--n-rail-height) - var(--n-offset));
 `),Q("&:focus",[m("rail",`
 box-shadow: var(--n-box-shadow-focus);
 `)]),w("round",[m("rail","border-radius: calc(var(--n-rail-height) / 2);",[m("button","border-radius: calc(var(--n-button-height) / 2);")])]),Xe("disabled",[Xe("icon",[w("rubber-band",[w("pressed",[m("rail",[m("button","max-width: var(--n-button-width-pressed);")])]),m("rail",[Q("&:active",[m("button","max-width: var(--n-button-width-pressed);")])]),w("active",[w("pressed",[m("rail",[m("button","left: calc(100% - var(--n-offset) - var(--n-button-width-pressed));")])]),m("rail",[Q("&:active",[m("button","left: calc(100% - var(--n-offset) - var(--n-button-width-pressed));")])])])])])]),w("active",[m("rail",[m("button","left: calc(100% - var(--n-button-width) - var(--n-offset))")])]),m("rail",`
 overflow: hidden;
 height: var(--n-rail-height);
 min-width: var(--n-rail-width);
 border-radius: var(--n-rail-border-radius);
 cursor: pointer;
 position: relative;
 transition:
 opacity .3s var(--n-bezier),
 background .3s var(--n-bezier),
 box-shadow .3s var(--n-bezier);
 background-color: var(--n-rail-color);
 `,[m("button-icon",`
 color: var(--n-icon-color);
 transition: color .3s var(--n-bezier);
 font-size: calc(var(--n-button-height) - 4px);
 position: absolute;
 left: 0;
 right: 0;
 top: 0;
 bottom: 0;
 display: flex;
 justify-content: center;
 align-items: center;
 line-height: 1;
 `,[We()]),m("button",`
 align-items: center; 
 top: var(--n-offset);
 left: var(--n-offset);
 height: var(--n-button-height);
 width: var(--n-button-width-pressed);
 max-width: var(--n-button-width);
 border-radius: var(--n-button-border-radius);
 background-color: var(--n-button-color);
 box-shadow: var(--n-button-box-shadow);
 box-sizing: border-box;
 cursor: inherit;
 content: "";
 position: absolute;
 transition:
 background-color .3s var(--n-bezier),
 left .3s var(--n-bezier),
 opacity .3s var(--n-bezier),
 max-width .3s var(--n-bezier),
 box-shadow .3s var(--n-bezier);
 `)]),w("active",[m("rail","background-color: var(--n-rail-color-active);")]),w("loading",[m("rail",`
 cursor: wait;
 `)]),w("disabled",[m("rail",`
 cursor: not-allowed;
 opacity: .5;
 `)])]),io=Object.assign(Object.assign({},ze.props),{size:{type:String,default:"medium"},value:{type:[String,Number,Boolean],default:void 0},loading:Boolean,defaultValue:{type:[String,Number,Boolean],default:!1},disabled:{type:Boolean,default:void 0},round:{type:Boolean,default:!0},"onUpdate:value":[Function,Array],onUpdateValue:[Function,Array],checkedValue:{type:[String,Number,Boolean],default:!0},uncheckedValue:{type:[String,Number,Boolean],default:!1},railStyle:Function,rubberBand:{type:Boolean,default:!0},onChange:[Function,Array]});let fe;const Qe=K({name:"Switch",props:io,slots:Object,setup(e){fe===void 0&&(typeof CSS<"u"?typeof CSS.supports<"u"?fe=CSS.supports("width","max(1px)"):fe=!1:fe=!0);const{mergedClsPrefixRef:r,inlineThemeDisabled:s}=qe(e),v=ze("Switch","-switch",ro,Zt,e,r),h=Ze(e),{mergedSizeRef:p,mergedDisabledRef:u}=h,d=$(e.defaultValue),H=et(e,"value"),T=tt(H,d),O=S(()=>T.value===e.checkedValue),D=$(!1),g=$(!1),j=S(()=>{const{railStyle:f}=e;if(f)return f({focused:g.value,checked:O.value})});function M(f){const{"onUpdate:value":A,onChange:W,onUpdateValue:te}=e,{nTriggerFormInput:se,nTriggerFormChange:de}=h;A&&ee(A,f),te&&ee(te,f),W&&ee(W,f),d.value=f,se(),de()}function _e(){const{nTriggerFormFocus:f}=h;f()}function ae(){const{nTriggerFormBlur:f}=h;f()}function R(){e.loading||u.value||(T.value!==e.checkedValue?M(e.checkedValue):M(e.uncheckedValue))}function ve(){g.value=!0,_e()}function Se(){g.value=!1,ae(),D.value=!1}function me(f){e.loading||u.value||f.key===" "&&(T.value!==e.checkedValue?M(e.checkedValue):M(e.uncheckedValue),D.value=!1)}function B(f){e.loading||u.value||f.key===" "&&(f.preventDefault(),D.value=!0)}const le=S(()=>{const{value:f}=p,{self:{opacityDisabled:A,railColor:W,railColorActive:te,buttonBoxShadow:se,buttonColor:de,boxShadowFocus:be,loadingColor:Re,textColor:Be,iconColor:$e,[Z("buttonHeight",f)]:F,[Z("buttonWidth",f)]:pe,[Z("buttonWidthPressed",f)]:ce,[Z("railHeight",f)]:V,[Z("railWidth",f)]:X,[Z("railBorderRadius",f)]:oe,[Z("buttonBorderRadius",f)]:Me},common:{cubicBezierEaseInOut:Ve}}=v.value;let Y,ne,ue;return fe?(Y=`calc((${V} - ${F}) / 2)`,ne=`max(${V}, ${F})`,ue=`max(${X}, calc(${X} + ${F} - ${V}))`):(Y=Oe((P(V)-P(F))/2),ne=Oe(Math.max(P(V),P(F))),ue=P(V)>P(F)?X:Oe(P(X)+P(F)-P(V))),{"--n-bezier":Ve,"--n-button-border-radius":Me,"--n-button-box-shadow":se,"--n-button-color":de,"--n-button-width":pe,"--n-button-width-pressed":ce,"--n-button-height":F,"--n-height":ne,"--n-offset":Y,"--n-opacity-disabled":A,"--n-rail-border-radius":oe,"--n-rail-color":W,"--n-rail-color-active":te,"--n-rail-height":V,"--n-rail-width":X,"--n-width":ue,"--n-box-shadow-focus":be,"--n-loading-color":Re,"--n-text-color":Be,"--n-icon-color":$e}}),_=s?Ae("switch",S(()=>p.value[0]),le,e):void 0;return{handleClick:R,handleBlur:Se,handleFocus:ve,handleKeyup:me,handleKeydown:B,mergedRailStyle:j,pressed:D,mergedClsPrefix:r,mergedValue:T,checked:O,mergedDisabled:u,cssVars:s?void 0:le,themeClass:_==null?void 0:_.themeClass,onRender:_==null?void 0:_.onRender}},render(){const{mergedClsPrefix:e,mergedDisabled:r,checked:s,mergedRailStyle:v,onRender:h,$slots:p}=this;h==null||h();const{checked:u,unchecked:d,icon:H,"checked-icon":T,"unchecked-icon":O}=p,D=!(Fe(H)&&Fe(T)&&Fe(O));return b("div",{role:"switch","aria-checked":s,class:[`${e}-switch`,this.themeClass,D&&`${e}-switch--icon`,s&&`${e}-switch--active`,r&&`${e}-switch--disabled`,this.round&&`${e}-switch--round`,this.loading&&`${e}-switch--loading`,this.pressed&&`${e}-switch--pressed`,this.rubberBand&&`${e}-switch--rubber-band`],tabindex:this.mergedDisabled?void 0:0,style:this.cssVars,onClick:this.handleClick,onFocus:this.handleFocus,onBlur:this.handleBlur,onKeyup:this.handleKeyup,onKeydown:this.handleKeydown},b("div",{class:`${e}-switch__rail`,"aria-hidden":"true",style:v},q(u,g=>q(d,j=>g||j?b("div",{"aria-hidden":!0,class:`${e}-switch__children-placeholder`},b("div",{class:`${e}-switch__rail-placeholder`},b("div",{class:`${e}-switch__button-placeholder`}),g),b("div",{class:`${e}-switch__rail-placeholder`},b("div",{class:`${e}-switch__button-placeholder`}),j)):null)),b("div",{class:`${e}-switch__button`},q(H,g=>q(T,j=>q(O,M=>b(jt,null,{default:()=>this.loading?b(Ft,{key:"loading",clsPrefix:e,strokeWidth:20}):this.checked&&(j||g)?b("div",{class:`${e}-switch__button-icon`,key:j?"checked-icon":"icon"},j||g):!this.checked&&(M||g)?b("div",{class:`${e}-switch__button-icon`,key:M?"unchecked-icon":"icon"},M||g):null})))),q(u,g=>g&&b("div",{key:"checked",class:`${e}-switch__checked`},g)),q(d,g=>g&&b("div",{key:"unchecked",class:`${e}-switch__unchecked`},g)))))}}),ao={xmlns:"http://www.w3.org/2000/svg","xmlns:xlink":"http://www.w3.org/1999/xlink",viewBox:"0 0 512 512"},lo=K({name:"ColorPaletteOutline",render:function(r,s){return L(),G("svg",ao,s[0]||(s[0]=[Pe('<path d="M430.11 347.9c-6.6-6.1-16.3-7.6-24.6-9c-11.5-1.9-15.9-4-22.6-10c-14.3-12.7-14.3-31.1 0-43.8l30.3-26.9c46.4-41 46.4-108.2 0-149.2c-34.2-30.1-80.1-45-127.8-45c-55.7 0-113.9 20.3-158.8 60.1c-83.5 73.8-83.5 194.7 0 268.5c41.5 36.7 97.5 55 152.9 55.4h1.7c55.4 0 110-17.9 148.8-52.4c14.4-12.7 11.99-36.6.1-47.7z" fill="none" stroke="currentColor" stroke-miterlimit="10" stroke-width="32"></path><circle cx="144" cy="208" r="32" fill="currentColor"></circle><circle cx="152" cy="311" r="32" fill="currentColor"></circle><circle cx="224" cy="144" r="32" fill="currentColor"></circle><circle cx="256" cy="367" r="48" fill="currentColor"></circle><circle cx="328" cy="144" r="32" fill="currentColor"></circle>',6)]))}}),so={xmlns:"http://www.w3.org/2000/svg","xmlns:xlink":"http://www.w3.org/1999/xlink",viewBox:"0 0 512 512"},co=K({name:"DesktopOutline",render:function(r,s){return L(),G("svg",so,s[0]||(s[0]=[o("rect",{x:"32",y:"64",width:"448",height:"320",rx:"32",ry:"32",fill:"none",stroke:"currentColor","stroke-linejoin":"round","stroke-width":"32"},null,-1),o("path",{stroke:"currentColor","stroke-linecap":"round","stroke-linejoin":"round","stroke-width":"32",d:"M304 448l-8-64h-80l-8 64h96z",fill:"currentColor"},null,-1),o("path",{fill:"none",stroke:"currentColor","stroke-linecap":"round","stroke-linejoin":"round","stroke-width":"32",d:"M368 448H144"},null,-1),o("path",{d:"M32 304v48a32.09 32.09 0 0 0 32 32h384a32.09 32.09 0 0 0 32-32v-48zm224 64a16 16 0 1 1 16-16a16 16 0 0 1-16 16z",fill:"currentColor"},null,-1)]))}}),uo={xmlns:"http://www.w3.org/2000/svg","xmlns:xlink":"http://www.w3.org/1999/xlink",viewBox:"0 0 512 512"},ho=K({name:"HelpCircleOutline",render:function(r,s){return L(),G("svg",uo,s[0]||(s[0]=[o("path",{d:"M256 80a176 176 0 1 0 176 176A176 176 0 0 0 256 80z",fill:"none",stroke:"currentColor","stroke-miterlimit":"10","stroke-width":"32"},null,-1),o("path",{d:"M200 202.29s.84-17.5 19.57-32.57C230.68 160.77 244 158.18 256 158c10.93-.14 20.69 1.67 26.53 4.45c10 4.76 29.47 16.38 29.47 41.09c0 26-17 37.81-36.37 50.8S251 281.43 251 296",fill:"none",stroke:"currentColor","stroke-linecap":"round","stroke-miterlimit":"10","stroke-width":"28"},null,-1),o("circle",{cx:"250",cy:"348",r:"20",fill:"currentColor"},null,-1)]))}}),fo={xmlns:"http://www.w3.org/2000/svg","xmlns:xlink":"http://www.w3.org/1999/xlink",viewBox:"0 0 512 512"},vo=K({name:"MoonOutline",render:function(r,s){return L(),G("svg",fo,s[0]||(s[0]=[o("path",{d:"M160 136c0-30.62 4.51-61.61 16-88C99.57 81.27 48 159.32 48 248c0 119.29 96.71 216 216 216c88.68 0 166.73-51.57 200-128c-26.39 11.49-57.38 16-88 16c-119.29 0-216-96.71-216-216z",fill:"none",stroke:"currentColor","stroke-linecap":"round","stroke-linejoin":"round","stroke-width":"32"},null,-1)]))}}),mo={xmlns:"http://www.w3.org/2000/svg","xmlns:xlink":"http://www.w3.org/1999/xlink",viewBox:"0 0 512 512"},bo=K({name:"OptionsOutline",render:function(r,s){return L(),G("svg",mo,s[0]||(s[0]=[Pe('<path fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="32" d="M368 128h80"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="32" d="M64 128h240"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="32" d="M368 384h80"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="32" d="M64 384h240"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="32" d="M208 256h240"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="32" d="M64 256h80"></path><circle cx="336" cy="128" r="32" fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="32"></circle><circle cx="176" cy="256" r="32" fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="32"></circle><circle cx="336" cy="384" r="32" fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="32"></circle>',9)]))}}),po={xmlns:"http://www.w3.org/2000/svg","xmlns:xlink":"http://www.w3.org/1999/xlink",viewBox:"0 0 512 512"},xo=K({name:"SunnyOutline",render:function(r,s){return L(),G("svg",po,s[0]||(s[0]=[Pe('<path fill="none" stroke="currentColor" stroke-linecap="round" stroke-miterlimit="10" stroke-width="32" d="M256 48v48"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-miterlimit="10" stroke-width="32" d="M256 416v48"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-miterlimit="10" stroke-width="32" d="M403.08 108.92l-33.94 33.94"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-miterlimit="10" stroke-width="32" d="M142.86 369.14l-33.94 33.94"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-miterlimit="10" stroke-width="32" d="M464 256h-48"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-miterlimit="10" stroke-width="32" d="M96 256H48"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-miterlimit="10" stroke-width="32" d="M403.08 403.08l-33.94-33.94"></path><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-miterlimit="10" stroke-width="32" d="M142.86 142.86l-33.94-33.94"></path><circle cx="256" cy="256" r="80" fill="none" stroke="currentColor" stroke-linecap="round" stroke-miterlimit="10" stroke-width="32"></circle>',9)]))}}),go="/developer.jpg",wo={class:"h-full flex flex-col p-6 md:p-10 w-full max-w-[1400px] mx-auto"},ko=o("div",{class:"mb-8"},[o("h1",{class:"text-3xl font-extrabold text-zinc-900 dark:text-white tracking-tight"},"系统设置"),o("p",{class:"text-zinc-500 text-sm mt-1"},"管理您的偏好设置与系统信息")],-1),yo={class:"flex-1 min-h-0"},Co={class:"flex items-center gap-2 py-2 px-1"},zo=o("span",{class:"font-medium"},"外观",-1),_o={class:"pl-8 pr-4 py-2 max-w-2xl space-y-12"},So=o("h3",{class:"text-base font-bold text-zinc-900 dark:text-white mb-4"},"主题模式",-1),Ro={class:"grid grid-cols-3 gap-4"},Bo=o("h3",{class:"text-base font-bold text-zinc-900 dark:text-white mb-4"},"强调色",-1),$o={class:"flex flex-wrap gap-4 items-center"},Mo=["onClick"],Vo=o("div",{class:"w-px h-8 bg-zinc-200 dark:bg-zinc-800 mx-2"},null,-1),To={class:"flex items-center gap-2"},Do=o("span",{class:"text-xs text-zinc-500 whitespace-nowrap"},"自定义:",-1),jo={class:"flex items-center gap-2 py-2 px-1"},Fo=o("span",{class:"font-medium"},"交互",-1),Oo={class:"pl-8 pr-4 py-2 max-w-2xl space-y-12"},Io={class:"flex justify-between mb-4"},No=o("h3",{class:"text-base font-bold text-zinc-900 dark:text-white"},"字体大小",-1),Ho={class:"text-xs font-mono bg-zinc-100 dark:bg-zinc-800 px-2 py-1 rounded text-zinc-600 dark:text-zinc-300"},Ao=o("div",{class:"flex justify-between text-[10px] text-zinc-400 mt-2 font-medium uppercase tracking-wide"},[o("span",null,"紧凑"),o("span",null,"标准"),o("span",null,"舒适")],-1),Po={class:"space-y-6"},Uo={class:"flex items-center justify-between"},Eo=o("div",null,[o("h4",{class:"font-medium text-zinc-900 dark:text-white"},"启用动画效果"),o("p",{class:"text-xs text-zinc-500 mt-0.5"},"关闭动画可提升低性能设备的流畅度")],-1),Lo={class:"flex items-center justify-between"},Ko=o("div",null,[o("h4",{class:"font-medium text-zinc-900 dark:text-white"},"紧凑模式"),o("p",{class:"text-xs text-zinc-500 mt-0.5"},"缩小间距，在屏幕上显示更多内容")],-1),Wo={class:"flex items-center gap-2 py-2 px-1"},Xo=o("span",{class:"font-medium"},"关于",-1),Yo={class:"pl-8 pr-4 py-2 max-w-xl"},Jo={class:"space-y-8"},Qo={class:"flex items-start gap-4"},Go={class:"w-12 h-12 rounded-xl bg-gradient-to-tr from-green-400 to-emerald-600 flex items-center justify-center shadow-lg shadow-green-500/30"},qo=o("h2",{class:"text-lg font-bold text-zinc-900 dark:text-white"},"打卡系统",-1),Zo={class:"text-sm text-zinc-500 mt-1"},en={class:"space-y-4 pt-8 border-t border-zinc-100 dark:border-zinc-800"},tn={class:"flex justify-between items-center py-2"},on=o("span",{class:"text-sm text-zinc-500"},"构建版本",-1),nn={class:"text-sm font-mono text-zinc-900 dark:text-white"},rn={class:"flex justify-between items-center py-2"},an=o("span",{class:"text-sm text-zinc-500"},"开发者",-1),ln=o("div",{class:"flex justify-between items-center py-2"},[o("span",{class:"text-sm text-zinc-500"},"版权所有"),o("span",{class:"text-sm text-zinc-900 dark:text-white"},"© 2026 All Rights Reserved")],-1),sn=o("div",{class:"pt-6 border-t border-zinc-100 dark:border-zinc-800"},[o("h3",{class:"text-sm font-bold text-zinc-900 dark:text-white mb-4"},"技术栈"),o("div",{class:"grid grid-cols-2 gap-y-6 gap-x-4"},[o("div",null,[o("div",{class:"text-xs text-zinc-500 mb-1 uppercase tracking-wider"},"Frontend"),o("div",{class:"text-sm font-bold text-zinc-800 dark:text-zinc-200"},"Vue 3 + TypeScript"),o("div",{class:"text-xs text-zinc-400 mt-0.5"},"Vite, Tailwind CSS, Naive UI, Pinia")]),o("div",null,[o("div",{class:"text-xs text-zinc-500 mb-1 uppercase tracking-wider"},"Backend"),o("div",{class:"text-sm font-bold text-zinc-800 dark:text-zinc-200"},"Spring Boot 3"),o("div",{class:"text-xs text-zinc-400 mt-0.5"},"Java 17, Spring Data JPA, PostgreSQL")])])],-1),dn={class:"relative w-[500px] max-w-[90vw] rounded-3xl overflow-hidden shadow-2xl"},cn=o("img",{src:go,alt:"Developer",class:"w-full h-auto block"},null,-1),un=o("div",{class:"absolute bottom-0 left-0 right-0 bg-gradient-to-t from-black/80 to-transparent p-8 pt-20 text-center"},[o("span",{class:"inline-block px-4 py-1.5 bg-white/10 backdrop-blur-md text-white text-xs font-bold rounded-full border border-white/20 uppercase tracking-widest mb-2"},"Lead Developer"),o("h3",{class:"text-2xl font-bold text-white"},"LIU YUXI")],-1),mn=K({__name:"Settings",setup(e){const r=Ot(),s=$("1.0.0.0"),v=$(!1),h=["#10b981","#3b82f6","#f97316","#8b5cf6","#ec4899","#0ea5e9","#eab308","#f43f5e","#6366f1","#14b8a6","#ef4444","#22c55e","#06b6d4","#d946ef","#f59e0b","#84cc16"];return It(()=>{Nt().then(p=>s.value=p)}),(p,u)=>(L(),G("div",wo,[ko,o("div",yo,[k(i(Jt),{type:"line",placement:"left",animated:"",class:"h-full"},{default:N(()=>[k(i(Ne),{name:"appearance",tab:"外观设置"},{tab:N(()=>[o("div",Co,[k(i(E),{size:"18",component:i(lo)},null,8,["component"]),zo])]),default:N(()=>[o("div",_o,[o("div",null,[So,o("div",Ro,[o("button",{class:U(["h-20 rounded-xl border transition-all flex flex-col items-center justify-center gap-2 group bg-transparent",[i(r).theme==="light"?"bg-primary/5 ring-1":"border-zinc-200 dark:border-zinc-800 hover:border-zinc-300 dark:hover:border-zinc-700"]]),style:he(i(r).theme==="light"?{borderColor:i(r).accentColor,"--tw-ring-color":i(r).accentColor,color:i(r).accentColor}:{}),onClick:u[0]||(u[0]=d=>i(r).setTheme("light"))},[k(i(E),{size:"20",component:i(xo),class:U(i(r).theme==="light"?"":"text-zinc-400 group-hover:text-zinc-600")},null,8,["component","class"]),o("span",{class:U(["text-xs font-bold",i(r).theme==="light"?"":"text-zinc-500"])},"浅色",2)],6),o("button",{class:U(["h-20 rounded-xl border transition-all flex flex-col items-center justify-center gap-2 group bg-transparent",[i(r).theme==="dark"?"bg-primary/5 ring-1":"border-zinc-200 dark:border-zinc-800 hover:border-zinc-300 dark:hover:border-zinc-700"]]),style:he(i(r).theme==="dark"?{borderColor:i(r).accentColor,"--tw-ring-color":i(r).accentColor,color:i(r).accentColor}:{}),onClick:u[1]||(u[1]=d=>i(r).setTheme("dark"))},[k(i(E),{size:"20",component:i(vo),class:U(i(r).theme==="dark"?"":"text-zinc-400 group-hover:text-zinc-600")},null,8,["component","class"]),o("span",{class:U(["text-xs font-bold",i(r).theme==="dark"?"":"text-zinc-500"])},"深色",2)],6),o("button",{class:U(["h-20 rounded-xl border transition-all flex flex-col items-center justify-center gap-2 group bg-transparent",[i(r).theme==="system"?"bg-primary/5 ring-1":"border-zinc-200 dark:border-zinc-800 hover:border-zinc-300 dark:hover:border-zinc-700"]]),style:he(i(r).theme==="system"?{borderColor:i(r).accentColor,"--tw-ring-color":i(r).accentColor,color:i(r).accentColor}:{}),onClick:u[2]||(u[2]=d=>i(r).setTheme("system"))},[k(i(E),{size:"20",component:i(co),class:U(i(r).theme==="system"?"":"text-zinc-400 group-hover:text-zinc-600")},null,8,["component","class"]),o("span",{class:U(["text-xs font-bold",i(r).theme==="system"?"":"text-zinc-500"])},"跟随系统",2)],6)])]),o("div",null,[Bo,o("div",$o,[(L(),G(At,null,Pt(h,d=>o("div",{key:d,class:"relative group cursor-pointer",onClick:H=>i(r).setAccentColor(d)},[o("div",{class:"w-10 h-10 rounded-full flex items-center justify-center transition-transform hover:scale-110 shadow-sm ring-2 ring-offset-2 dark:ring-offset-black",style:he({backgroundColor:d,"--tw-ring-color":i(r).accentColor===d?d:"transparent"})},[i(r).accentColor===d?(L(),Ut(i(E),{key:0,component:i(Et),color:"white",size:"18"},null,8,["component"])):Lt("",!0)],4)],8,Mo)),64)),Vo,o("div",To,[Do,k(i(Kt),{value:i(r).accentColor,"onUpdate:value":u[3]||(u[3]=d=>i(r).setAccentColor(d)),placeholder:"#HEX",size:"small",class:"!w-28 font-mono"},{prefix:N(()=>[o("div",{class:"w-3 h-3 rounded-full border border-zinc-200 dark:border-zinc-700",style:he({backgroundColor:i(r).accentColor})},null,4)]),_:1},8,["value"])])])])])]),_:1}),k(i(Ne),{name:"behavior",tab:"交互习惯"},{tab:N(()=>[o("div",jo,[k(i(E),{size:"18",component:i(bo)},null,8,["component"]),Fo])]),default:N(()=>[o("div",Oo,[o("div",null,[o("div",Io,[No,o("span",Ho,Ie(i(r).fontSizeScale)+"%",1)]),k(i(no),{value:i(r).fontSizeScale,"onUpdate:value":u[4]||(u[4]=d=>i(r).fontSizeScale=d),min:85,max:115,step:5,"format-tooltip":d=>`${d}%`},null,8,["value","format-tooltip"]),Ao]),o("div",Po,[o("div",Uo,[Eo,k(i(Qe),{value:i(r).enableAnimations,"onUpdate:value":u[5]||(u[5]=d=>i(r).enableAnimations=d)},null,8,["value"])]),o("div",Lo,[Ko,k(i(Qe),{value:i(r).compactMode,"onUpdate:value":u[6]||(u[6]=d=>i(r).compactMode=d)},null,8,["value"])])])])]),_:1}),k(i(Ne),{name:"about",tab:"关于系统"},{tab:N(()=>[o("div",Wo,[k(i(E),{size:"18",component:i(ho)},null,8,["component"]),Xo])]),default:N(()=>[o("div",Yo,[o("div",Jo,[o("div",Qo,[o("div",Go,[k(i(E),{size:"28",component:i(Wt),color:"white"},null,8,["component"])]),o("div",null,[qo,o("p",Zo,"Version "+Ie(s.value),1)])]),o("div",en,[o("div",tn,[on,o("span",nn,"Build "+Ie(s.value),1)]),o("div",rn,[an,o("button",{class:"text-sm font-medium text-primary hover:underline",onClick:u[7]||(u[7]=d=>v.value=!0)}," Designed by LIU YUXI ")]),ln]),sn])])]),_:1})]),_:1})]),k(i(Ht),{show:v.value,"onUpdate:show":u[9]||(u[9]=d=>v.value=d)},{default:N(()=>[o("div",dn,[cn,un,k(i(Xt),{text:"",circle:"",class:"absolute top-4 right-4 text-white hover:bg-black/40",onClick:u[8]||(u[8]=d=>v.value=!1)},{icon:N(()=>[k(i(E),{size:"24",component:i(Yt)},null,8,["component"])]),_:1})])]),_:1},8,["show"])]))}});export{mn as default};
