(ns aoc.y2024.d21
  (:require
    [clojure.string :as str]))

(defn parse-input [input]
  (str/split-lines input))

(def numeric-keypad {:rows {\7 0 \8 0 \9 0
                            \4 1 \5 1 \6 1
                            \1 2 \2 2 \3 2
                                 \0 3 \A 3}
                     :cols {\7 0 \8 1 \9 2
                            \4 0 \5 1 \6 2
                            \1 0 \2 1 \3 2
                                 \0 1 \A 2}
                     :dirs {:up \^
                            :right \>
                            :down \v
                            :left \<}})

; rotated counter-clockwise
(def directional-keypad {:rows {\A 0 \> 0
                                \^ 1 \v 1
                                     \< 2}
                         :cols {\A 0 \> 1
                                \^ 0 \v 1
                                     \< 1}
                         :dirs {:up \>
                                :right \v
                                :down \<
                                :left \^}})

(defn keypad-path [{{:keys [up right down left]} :dirs :keys [rows cols]}]
  (let [row+col (juxt rows cols)]
    (fn [from to]
      (let [[from-row from-col] (row+col from)
            [to-row to-col] (row+col to)
            horizontal-distance (- to-col from-col)
            vertical-distance (- to-row from-row)
            above? (pos? vertical-distance)
            below? (neg? vertical-distance)
            same-row? (zero? vertical-distance)
            left-of? (pos? horizontal-distance)
            right-of? (neg? horizontal-distance)
            same-col? (zero? horizontal-distance)
            directly-above? (and above? same-col?)
            directly-below? (and below? same-col?)
            directly-left-of? (and left-of? same-row?)
            directly-right-of? (and right-of? same-row?)]
        (cond
          (and above? left-of?)
          (concat (repeat horizontal-distance right)
                  (repeat vertical-distance down))

          directly-above?
          (repeat vertical-distance down)

          (and above? right-of?)
          #_(concat (repeat vertical-distance down)
                    (repeat (abs horizontal-distance) left))
          (concat (repeat (abs horizontal-distance) left)
                  (repeat vertical-distance down))

          directly-left-of?
          (repeat horizontal-distance right)

          directly-right-of?
          (repeat (abs horizontal-distance) left)

          (and below? left-of?)
          (concat (repeat (abs vertical-distance) up)
                  (repeat horizontal-distance right))

          directly-below?
          (repeat (abs vertical-distance) up)

          (and below? right-of?)
          ; gross!
          (if (< from-row (apply max (vals rows)))
            (concat (repeat (abs horizontal-distance) left)
                    (repeat (abs vertical-distance) up))
            (concat (repeat (abs vertical-distance) up)
                    (repeat (abs horizontal-distance) left)))

          :else ; (= from to)
          [])))))


(def numeric-keypad-path (keypad-path numeric-keypad))

(def directional-keypad-path (keypad-path directional-keypad))

(defn presses
  ([path-fn buttons]
   (presses path-fn buttons \A []))
  ([path-fn [to & buttons] from acc]
   (if (nil? to)
     acc
     (recur path-fn buttons to (-> acc
                                   (into (path-fn from to))
                                   (conj \A))))))

(defn complexity [code]
  (let [robot-1 (presses numeric-keypad-path code)
        robot-2 (presses directional-keypad-path robot-1)
        me (presses directional-keypad-path robot-2)]
    ; #p (str/join robot-1)
    ; #p (str/join robot-2)
    ; #p (str/join me)
    (* (count me) (Long/parseLong (subs code 0 3)))))

; <v<A>>^AvA^A<v A<  AA>>^A Av  A<^A>AAv A^A<vA>^AA<A>A<v<A>A>^ AAAvA<^A>A
; v<<A>>^AvA^Av<<A>>^AAv< A<A>>^A  AvAA^<A>Av<A>^AA<A>Av< A<A>>^AAAvA^<A>A

; <    A    >  A  v   <  < A    A >  ^   A  A >  A  v   A   A ^  A  <    v  A   A A >  ^   A
; <v<A >>^A vA ^A <vA <A A >>^A A vA <^A >A A vA ^A <vA >^A A <A >A <v<A >A >^A A A vA <^A >A
; <A>Av<<AA>^AA>AvAA^A<vAAA>^A

; <    A    >  A  <    A    A v   <  A    A >  > ^   A  v   A   A ^  A  v   <  A    A A >  ^   A
; v<<A >>^A vA ^A v<<A >>^A A v<A <A >>^A A vA A ^<A >A v<A >^A A <A >A v<A <A >>^A A A vA ^<A >A
; <A>A<AAv<AA>>^AvAA^Av<AAA>^A

; <A>Av<<AA>^AA>AvAA^A<vAAA>^A
;(frequencies "<A>Av<<AA>^AA>AvAA^A<vAAA>^A")
; <A>A<AAv<AA>>^AvAA^Av<AAA>^A
;(frequencies "<A>A<AAv<AA>>^AvAA^Av<AAA>^A")

; ^  A  <    < ^   ^ A  >  > A  v   v v A
; <A >A v<<A A >^A A >A vA A ^A <vA A A >^A

; ^  A  ^  ^ <   < A    >  > A  v   v v A
; <A >A <A A v<A A >>^A vA A ^A v<A A A >^A

;(complexity "379A")
;(presses numeric-keypad-path "379A")

;(numeric-keypad-path \3 \7)

(defn part-1 [input]
  (let [codes (parse-input input)]
    (transduce
      (map complexity)
      +
      codes)))

(defn part-2 [input])

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2024 21 #_"example")]
    (part-1 in)))

; 159436: too high
