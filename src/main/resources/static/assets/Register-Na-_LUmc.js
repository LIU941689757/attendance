import{c,a as E,b as x,d as j,i as B,e as A,f as W,h as u,g as ue,j as pe,u as X,k as me,l as Y,s as fe,m as ve,p as he,r as D,N as xe,n as M,o as O,F as K,t as be,q,v as H,w as b,x as ge,y as G,E as we,z as _e,A as ze,B as U,C as T,D as i,G as s,H as r,I as e,J as L,K as $,L as h,M as N,O as ye,P as k,Q as I,R,S as z,T as J,U as ke,V as Q,W as F,X as Se,Y as Ce,Z as Te,_ as Ne,$ as Ie,a0 as Pe}from"./index-C_M0tTTn.js";import{N as $e}from"./Spin-BgsIglLP.js";import{F as Re,C as He,M as Ee}from"./MailOutline-Df1JG52g.js";import{N as je}from"./InputNumber-6YYmxAt_.js";import"./Add-CNhcf2Tc.js";const Ue=c("steps",`
 width: 100%;
 display: flex;
`,[c("step",`
 position: relative;
 display: flex;
 flex: 1;
 `,[E("disabled","cursor: not-allowed"),E("clickable",`
 cursor: pointer;
 `),x("&:last-child",[c("step-splitor","display: none;")])]),c("step-splitor",`
 background-color: var(--n-splitor-color);
 margin-top: calc(var(--n-step-header-font-size) / 2);
 height: 1px;
 flex: 1;
 align-self: flex-start;
 margin-left: 12px;
 margin-right: 12px;
 transition:
 color .3s var(--n-bezier),
 background-color .3s var(--n-bezier);
 `),c("step-content","flex: 1;",[c("step-content-header",`
 color: var(--n-header-text-color);
 margin-top: calc(var(--n-indicator-size) / 2 - var(--n-step-header-font-size) / 2);
 line-height: var(--n-step-header-font-size);
 font-size: var(--n-step-header-font-size);
 position: relative;
 display: flex;
 font-weight: var(--n-step-header-font-weight);
 margin-left: 9px;
 transition:
 color .3s var(--n-bezier),
 background-color .3s var(--n-bezier);
 `,[j("title",`
 white-space: nowrap;
 flex: 0;
 `)]),j("description",`
 color: var(--n-description-text-color);
 margin-top: 12px;
 margin-left: 9px;
 transition:
 color .3s var(--n-bezier),
 background-color .3s var(--n-bezier);
 `)]),c("step-indicator",`
 background-color: var(--n-indicator-color);
 box-shadow: 0 0 0 1px var(--n-indicator-border-color);
 height: var(--n-indicator-size);
 width: var(--n-indicator-size);
 border-radius: 50%;
 display: flex;
 align-items: center;
 justify-content: center;
 transition:
 background-color .3s var(--n-bezier),
 box-shadow .3s var(--n-bezier);
 `,[c("step-indicator-slot",`
 position: relative;
 width: var(--n-indicator-icon-size);
 height: var(--n-indicator-icon-size);
 font-size: var(--n-indicator-icon-size);
 line-height: var(--n-indicator-icon-size);
 `,[j("index",`
 display: inline-block;
 text-align: center;
 position: absolute;
 left: 0;
 top: 0;
 white-space: nowrap;
 font-size: var(--n-indicator-index-font-size);
 width: var(--n-indicator-icon-size);
 height: var(--n-indicator-icon-size);
 line-height: var(--n-indicator-icon-size);
 color: var(--n-indicator-text-color);
 transition: color .3s var(--n-bezier);
 `,[B()]),c("icon",`
 color: var(--n-indicator-text-color);
 transition: color .3s var(--n-bezier);
 `,[B()]),c("base-icon",`
 color: var(--n-indicator-text-color);
 transition: color .3s var(--n-bezier);
 `,[B()])])]),E("vertical","flex-direction: column;",[A("show-description",[x(">",[c("step","padding-bottom: 8px;")])]),x(">",[c("step","margin-bottom: 16px;",[x("&:last-child","margin-bottom: 0;"),x(">",[c("step-indicator",[x(">",[c("step-splitor",`
 position: absolute;
 bottom: -8px;
 width: 1px;
 margin: 0 !important;
 left: calc(var(--n-indicator-size) / 2);
 height: calc(100% - var(--n-indicator-size));
 `)])]),c("step-content",[j("description","margin-top: 8px;")])])])])]),E("content-bottom",[A("vertical",[x(">",[c("step","flex-direction: column",[x(">",[c("step-line","display: flex;",[x(">",[c("step-splitor",`
 margin-top: 0;
 align-self: center;
 `)])])]),x(">",[c("step-content","margin-top: calc(var(--n-indicator-size) / 2 - var(--n-step-header-font-size) / 2);",[c("step-content-header",`
 margin-left: 0;
 `),c("step-content__description",`
 margin-left: 0;
 `)])])])])])])]);function Fe(t,p){return typeof t!="object"||t===null||Array.isArray(t)?null:(t.props||(t.props={}),t.props.internalIndex=p+1,t)}function Ve(t){return t.map((p,d)=>Fe(p,d))}const Be=Object.assign(Object.assign({},Y.props),{current:Number,status:{type:String,default:"process"},size:{type:String,default:"medium"},vertical:Boolean,contentPlacement:{type:String,default:"right"},"onUpdate:current":[Function,Array],onUpdateCurrent:[Function,Array]}),Z=ve("n-steps"),Oe=W({name:"Steps",props:Be,slots:Object,setup(t,{slots:p}){const{mergedClsPrefixRef:d,mergedRtlRef:a}=X(t),v=me("Steps",a,d),w=Y("Steps","-steps",Ue,fe,t,d);return he(Z,{props:t,mergedThemeRef:w,mergedClsPrefixRef:d,stepsSlots:p}),{mergedClsPrefix:d,rtlEnabled:v}},render(){const{mergedClsPrefix:t}=this;return u("div",{class:[`${t}-steps`,this.rtlEnabled&&`${t}-steps--rtl`,this.vertical&&`${t}-steps--vertical`,this.contentPlacement==="bottom"&&`${t}-steps--content-bottom`]},Ve(ue(pe(this))))}}),Le={status:String,title:String,description:String,disabled:Boolean,internalIndex:{type:Number,default:0}},V=W({name:"Step",props:Le,slots:Object,setup(t){const p=_e(Z,null);p||be("step","`n-step` must be placed inside `n-steps`.");const{inlineThemeDisabled:d}=X(),{props:a,mergedThemeRef:v,mergedClsPrefixRef:w,stepsSlots:o}=p,S=q(a,"vertical"),C=q(a,"contentPlacement"),_=H(()=>{const{status:n}=t;if(n)return n;{const{internalIndex:l}=t,{current:P}=a;if(P===void 0)return"process";if(l<P)return"finish";if(l===P)return a.status||"process";if(l>P)return"wait"}return"process"}),y=H(()=>{const{value:n}=_,{size:l}=a,{common:{cubicBezierEaseInOut:P},self:{stepHeaderFontWeight:ee,[b("stepHeaderFontSize",l)]:te,[b("indicatorIndexFontSize",l)]:se,[b("indicatorSize",l)]:oe,[b("indicatorIconSize",l)]:ne,[b("indicatorTextColor",n)]:ie,[b("indicatorBorderColor",n)]:le,[b("headerTextColor",n)]:ae,[b("splitorColor",n)]:re,[b("indicatorColor",n)]:ce,[b("descriptionTextColor",n)]:de}}=v.value;return{"--n-bezier":P,"--n-description-text-color":de,"--n-header-text-color":ae,"--n-indicator-border-color":le,"--n-indicator-color":ce,"--n-indicator-icon-size":ne,"--n-indicator-index-font-size":se,"--n-indicator-size":oe,"--n-indicator-text-color":ie,"--n-splitor-color":re,"--n-step-header-font-size":te,"--n-step-header-font-weight":ee}}),f=d?ge("step",H(()=>{const{value:n}=_,{size:l}=a;return`${n[0]}${l[0]}`}),y,a):void 0,m=H(()=>{if(t.disabled)return;const{onUpdateCurrent:n,"onUpdate:current":l}=a;return n||l?()=>{n&&G(n,t.internalIndex),l&&G(l,t.internalIndex)}:void 0});return{stepsSlots:o,mergedClsPrefix:w,vertical:S,mergedStatus:_,handleStepClick:m,cssVars:d?void 0:y,themeClass:f==null?void 0:f.themeClass,onRender:f==null?void 0:f.onRender,contentPlacement:C}},render(){const{mergedClsPrefix:t,onRender:p,handleStepClick:d,disabled:a,contentPlacement:v,vertical:w}=this,o=D(this.$slots.default,f=>{const m=f||this.description;return m?u("div",{class:`${t}-step-content__description`},m):null}),S=u("div",{class:`${t}-step-splitor`}),C=u("div",{class:`${t}-step-indicator`,key:v},u("div",{class:`${t}-step-indicator-slot`},u(xe,null,{default:()=>D(this.$slots.icon,f=>{const{mergedStatus:m,stepsSlots:n}=this;return m==="finish"||m==="error"?m==="finish"?u(M,{clsPrefix:t,key:"finish"},{default:()=>O(n["finish-icon"],()=>[u(Re,null)])}):m==="error"?u(M,{clsPrefix:t,key:"error"},{default:()=>O(n["error-icon"],()=>[u(we,null)])}):null:f||u("div",{key:this.internalIndex,class:`${t}-step-indicator-slot__index`},this.internalIndex)})})),w?S:null),_=u("div",{class:`${t}-step-content`},u("div",{class:`${t}-step-content-header`},u("div",{class:`${t}-step-content-header__title`},O(this.$slots.title,()=>[this.title])),!w&&v==="right"?S:null),o);let y;return!w&&v==="bottom"?y=u(K,null,u("div",{class:`${t}-step-line`},C,S),_):y=u(K,null,C,_),p==null||p(),u("div",{class:[`${t}-step`,a&&`${t}-step--disabled`,!a&&d&&`${t}-step--clickable`,this.themeClass,o&&`${t}-step--show-description`,`${t}-step--${this.mergedStatus}-status`],style:this.cssVars,onClick:d},y)}}),g=t=>(Se("data-v-cea150e5"),t=t(),Ce(),t),We={class:"fixed inset-0 overflow-hidden font-sans bg-black flex flex-col md:flex-row"},Ae={class:"absolute inset-0 z-0 bg-black"},De={class:"relative z-20 w-full md:w-[400px] lg:w-[480px] h-auto md:h-full bg-black/80 backdrop-blur-2xl border-b md:border-b-0 md:border-r border-white/10 flex flex-col justify-between p-8 md:p-12 shadow-2xl"},Me=g(()=>i("h2",{class:"text-3xl font-bold text-white mb-2 tracking-tight"},"创建账户",-1)),Ke=g(()=>i("p",{class:"text-sm text-zinc-400 mb-12 leading-relaxed"},[z(" 加入我们，开启高效协作之旅。"),i("br"),z(" 只需几步即可完成配置。 ")],-1)),qe={class:"hidden md:block"},Ge={class:"hidden md:block text-[10px] text-zinc-600 font-mono"},Je={class:"relative z-10 flex-1 h-full overflow-y-auto flex flex-col items-center justify-center p-6 md:p-12"},Qe={class:"w-full max-w-lg animate-fly-in-up relative"},Xe=g(()=>i("div",{class:"absolute inset-0 bg-black/90 blur-3xl rounded-full scale-125 opacity-100 -z-10"},null,-1)),Ye={class:"relative z-10 p-8"},Ze={class:"md:hidden mb-8 text-center"},et={class:"text-[10px] text-zinc-500 font-mono mb-2"},tt={class:"text-xl font-bold text-white"},st={key:0,class:"absolute inset-0 bg-black/60 backdrop-blur-sm z-50 flex flex-col items-center justify-center rounded-3xl animate-fade-in"},ot=g(()=>i("p",{class:"text-green-500 mt-4 font-bold tracking-widest animate-pulse"},"注册中...",-1)),nt={key:1,class:"flex flex-col animate-slide-in-right"},it=g(()=>i("div",{class:"hidden md:block mb-8"},[i("h3",{class:"text-2xl font-bold text-white"},"完善个人信息"),i("p",{class:"text-zinc-500 text-sm mt-1"},"请填写您的真实信息以便于管理")],-1)),lt={class:"space-y-5"},at={class:"flex justify-end pt-8"},rt={key:2,class:"flex flex-col animate-slide-in-right"},ct=g(()=>i("div",{class:"hidden md:block mb-8"},[i("h3",{class:"text-2xl font-bold text-white"},"设置登录账号"),i("p",{class:"text-zinc-500 text-sm mt-1"},"为了您的账户安全，请设置强密码")],-1)),dt={class:"space-y-5"},ut=g(()=>i("div",{class:"flex justify-between items-center w-full"},[i("span",null,"登录密码 (必填)"),i("span",{class:"text-[10px] text-orange-500/80 bg-orange-500/10 px-1.5 py-0.5 rounded border border-orange-500/20"},"需8位以上")],-1)),pt={class:"flex justify-between pt-8"},mt={key:3,class:"flex flex-col animate-slide-in-right"},ft=g(()=>i("div",{class:"hidden md:block mb-8"},[i("h3",{class:"text-2xl font-bold text-white"},"考勤规则配置"),i("p",{class:"text-zinc-500 text-sm mt-1"},"设置您的默认工作时间")],-1)),vt={class:"space-y-6"},ht={class:"grid grid-cols-2 gap-5"},xt={class:"grid grid-cols-2 gap-5"},bt={class:"flex justify-between pt-8"},gt={key:4,class:"flex flex-col items-center justify-center animate-fade-in text-center py-10"},wt={class:"w-24 h-24 rounded-full bg-green-500/20 flex items-center justify-center mb-8 animate-bounce"},_t=g(()=>i("h2",{class:"text-3xl font-bold text-white mb-3"},"注册成功!",-1)),zt=g(()=>i("p",{class:"text-zinc-400 mb-10 text-lg"},"您的账户已创建完毕，现在可以开始使用了。",-1)),yt={key:5,class:"text-center mt-4"},kt=W({__name:"Register",setup(t){const p=Te(),d=ze(),a=U(1),v=U(!1),w=U(!1),o=U({fullName:"",phone:"",email:"",username:"",password:"",confirmPassword:"",workStartTime:"09:00",workEndTime:"18:00",monthlyWorkTimeLimit:160,restStartTime:"12:00",restEndTime:"13:00"}),S=H(()=>!!o.value.fullName);function C(){if(a.value===1&&!S.value){d.error("请输入您的姓名");return}if(a.value===2){if(!o.value.username){d.error("请输入登录账号");return}if(!o.value.password){d.error("请输入登录密码");return}if(o.value.password!==o.value.confirmPassword){d.error("两次密码输入不一致");return}}a.value++}function _(){a.value>1&&a.value--}async function y(){v.value=!0,await new Promise(m=>setTimeout(m,2e3));try{await Ie(o.value.username,o.value.password,{fullName:o.value.fullName,phone:o.value.phone,email:o.value.email,workStartTime:o.value.workStartTime,workEndTime:o.value.workEndTime,monthlyWorkTimeLimit:o.value.monthlyWorkTimeLimit,restStartTime:o.value.restStartTime,restEndTime:o.value.restEndTime}),w.value=!0,a.value=4}catch(m){d.error(m.message||"注册失败")}finally{v.value=!1}}function f(){p.push("/login")}return(m,n)=>(I(),T("div",We,[i("div",Ae,[s(Ne,{"glitch-speed":50,"center-vignette":!0,"outer-vignette":!1,smooth:!0,colors:["#2c3e50","#ffffff","#1a1a1a"]})]),i("div",De,[i("div",null,[Me,Ke,i("div",qe,[s(e(Oe),{vertical:"",current:a.value,status:"process"},{default:r(()=>[s(e(V),{title:"基本信息",description:"个人资料"}),s(e(V),{title:"账号安全",description:"登录凭证"}),s(e(V),{title:"考勤配置",description:"工作规则"}),s(e(V),{title:"完成注册",description:"开始使用"})]),_:1},8,["current"])])]),i("div",Ge," ID: "+L(new Date().getTime().toString().slice(-6)),1)]),i("div",Je,[i("div",Qe,[Xe,i("div",Ye,[i("div",Ze,[i("div",et,"STEP "+L(a.value)+"/4",1),i("h2",tt,L(a.value===1?"完善个人信息":a.value===2?"设置登录账号":a.value===3?"考勤规则配置":"注册成功"),1)]),v.value?(I(),T("div",st,[s(e($e),{size:"large",stroke:"#10b981"}),ot])):$("",!0),a.value===1?(I(),T("div",nt,[it,i("div",lt,[s(e(h),{label:"真实姓名 (必填)",class:"!mb-0"},{default:r(()=>[s(e(R),{value:o.value.fullName,"onUpdate:value":n[0]||(n[0]=l=>o.value.fullName=l),placeholder:"请输入您的姓名",size:"large",class:"!bg-zinc-900/80 !border-zinc-700 !text-white !rounded-xl"},null,8,["value"])]),_:1}),s(e(h),{label:"手机号码 (选填)",class:"!mb-0"},{default:r(()=>[s(e(R),{value:o.value.phone,"onUpdate:value":n[1]||(n[1]=l=>o.value.phone=l),placeholder:"请输入手机号",size:"large",class:"!bg-zinc-900/80 !border-zinc-700 !text-white !rounded-xl"},{prefix:r(()=>[s(e(k),{component:e(He)},null,8,["component"])]),_:1},8,["value"])]),_:1}),s(e(h),{label:"电子邮箱 (选填)",class:"!mb-0"},{default:r(()=>[s(e(R),{value:o.value.email,"onUpdate:value":n[2]||(n[2]=l=>o.value.email=l),placeholder:"请输入邮箱地址",size:"large",class:"!bg-zinc-900/80 !border-zinc-700 !text-white !rounded-xl"},{prefix:r(()=>[s(e(k),{component:e(Ee)},null,8,["component"])]),_:1},8,["value"])]),_:1})]),i("div",at,[s(e(N),{type:"primary",color:"#10b981",size:"large",class:"!px-10 !rounded-xl !font-bold shadow-lg shadow-green-900/20",onClick:C},{icon:r(()=>[s(e(k),{component:e(J)},null,8,["component"])]),default:r(()=>[z(" 下一步 ")]),_:1})])])):$("",!0),a.value===2?(I(),T("div",rt,[ct,i("div",dt,[s(e(h),{label:"登录账号 (必填)",class:"!mb-0"},{default:r(()=>[s(e(R),{value:o.value.username,"onUpdate:value":n[3]||(n[3]=l=>o.value.username=l),placeholder:"设置用户名",size:"large",class:"!bg-zinc-900/80 !border-zinc-700 !text-white !rounded-xl"},{prefix:r(()=>[s(e(k),{component:e(ke)},null,8,["component"])]),_:1},8,["value"])]),_:1}),s(e(h),{class:"!mb-0"},{label:r(()=>[ut]),default:r(()=>[s(e(R),{value:o.value.password,"onUpdate:value":n[4]||(n[4]=l=>o.value.password=l),type:"password","show-password-on":"click",placeholder:"设置密码",size:"large",class:"!bg-zinc-900/80 !border-zinc-700 !text-white !rounded-xl"},{prefix:r(()=>[s(e(k),{component:e(Q)},null,8,["component"])]),_:1},8,["value"])]),_:1}),s(e(h),{label:"确认密码 (必填)",class:"!mb-0"},{default:r(()=>[s(e(R),{value:o.value.confirmPassword,"onUpdate:value":n[5]||(n[5]=l=>o.value.confirmPassword=l),type:"password","show-password-on":"click",placeholder:"再次输入密码",size:"large",class:"!bg-zinc-900/80 !border-zinc-700 !text-white !rounded-xl"},{prefix:r(()=>[s(e(k),{component:e(Q)},null,8,["component"])]),_:1},8,["value"])]),_:1})]),i("div",pt,[s(e(N),{quaternary:"",class:"!text-zinc-400 hover:!text-white",onClick:_},{default:r(()=>[z("上一步")]),_:1}),s(e(N),{type:"primary",color:"#10b981",size:"large",class:"!px-10 !rounded-xl !font-bold shadow-lg shadow-green-900/20",onClick:C},{icon:r(()=>[s(e(k),{component:e(J)},null,8,["component"])]),default:r(()=>[z(" 下一步 ")]),_:1})])])):$("",!0),a.value===3?(I(),T("div",mt,[ft,i("div",vt,[i("div",ht,[s(e(h),{label:"上班时间",class:"!mb-0"},{default:r(()=>[s(e(F),{"formatted-value":o.value.workStartTime,"onUpdate:formattedValue":n[6]||(n[6]=l=>o.value.workStartTime=l),"value-format":"HH:mm",format:"HH:mm",size:"large",class:"w-full"},null,8,["formatted-value"])]),_:1}),s(e(h),{label:"下班时间",class:"!mb-0"},{default:r(()=>[s(e(F),{"formatted-value":o.value.workEndTime,"onUpdate:formattedValue":n[7]||(n[7]=l=>o.value.workEndTime=l),"value-format":"HH:mm",format:"HH:mm",size:"large",class:"w-full"},null,8,["formatted-value"])]),_:1})]),i("div",xt,[s(e(h),{label:"午休开始",class:"!mb-0"},{default:r(()=>[s(e(F),{"formatted-value":o.value.restStartTime,"onUpdate:formattedValue":n[8]||(n[8]=l=>o.value.restStartTime=l),"value-format":"HH:mm",format:"HH:mm",size:"large",class:"w-full"},null,8,["formatted-value"])]),_:1}),s(e(h),{label:"午休结束",class:"!mb-0"},{default:r(()=>[s(e(F),{"formatted-value":o.value.restEndTime,"onUpdate:formattedValue":n[9]||(n[9]=l=>o.value.restEndTime=l),"value-format":"HH:mm",format:"HH:mm",size:"large",class:"w-full"},null,8,["formatted-value"])]),_:1})]),s(e(h),{label:"月工时目标 (小时)",class:"!mb-0"},{default:r(()=>[s(e(je),{value:o.value.monthlyWorkTimeLimit,"onUpdate:value":n[10]||(n[10]=l=>o.value.monthlyWorkTimeLimit=l),size:"large",class:"w-full",min:0},null,8,["value"])]),_:1})]),i("div",bt,[s(e(N),{quaternary:"",class:"!text-zinc-400 hover:!text-white",onClick:_},{default:r(()=>[z("上一步")]),_:1}),s(e(N),{type:"primary",color:"#10b981",size:"large",class:"!px-10 !rounded-xl !font-bold shadow-lg shadow-green-900/20",loading:v.value,onClick:y},{default:r(()=>[z(" 完成注册 ")]),_:1},8,["loading"])])])):$("",!0),a.value===4?(I(),T("div",gt,[i("div",wt,[s(e(k),{size:"56",color:"#10b981",component:e(ye)},null,8,["component"])]),_t,zt,s(e(N),{type:"primary",color:"#10b981",size:"large",class:"!px-12 !rounded-xl !font-bold shadow-lg shadow-green-900/20",onClick:f},{default:r(()=>[z(" 去登录 ")]),_:1})])):$("",!0),a.value<4?(I(),T("div",yt,[s(e(N),{text:"",class:"!text-zinc-500 hover:!text-white !text-xs",onClick:f},{default:r(()=>[z(" 已有账号？直接登录 ")]),_:1})])):$("",!0)])])])]))}}),Pt=Pe(kt,[["__scopeId","data-v-cea150e5"]]);export{Pt as default};
