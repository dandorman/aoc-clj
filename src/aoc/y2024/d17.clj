(ns aoc.y2024.d17
  (:require
    [aoc.util :as u]
    [clojure.edn :as edn]
    [clojure.math :as math]
    [clojure.string :as str])
  (:import [java.util.concurrent Executors]))

(defn parse-input [input]
  (let [[registers [program]] (u/contiguous-lines input)
        [a b c] (map #(->> % (re-find #"\d+") Long/parseLong) registers)
        [_ program] (str/split program #" ")
        program (edn/read-string (str \[ program \]))]
    {:a a
     :b b
     :c c
     :program program
     :pointer 0
     :output []}))

(defn literal-operand [{:keys [program pointer]}]
  (nth program (inc pointer)))

(defn combo-operand [{:keys [a b c program pointer]}]
  (let [operand (nth program (inc pointer))]
    (case operand
      0 0
      1 1
      2 2
      3 3
      4 a
      5 b
      6 c
      (throw (ex-info "invalid operand" {:operand operand})))))

(defmulti step (fn [{:keys [pointer program]}] (nth program pointer)))

; adv
(defmethod step 0
  [computer]
  (-> computer
      (assoc! :a (bit-shift-right (:a computer) (combo-operand computer)))
      (assoc! :pointer (+ (:pointer computer) 2))))

; bxl
(defmethod step 1
  [computer]
  (-> computer
      (assoc! :b (bit-xor (:b computer) (literal-operand computer)))
      (assoc! :pointer (+ (:pointer computer) 2))))

; bst
(defmethod step 2
  [computer]
  (-> computer
      (assoc! :b (bit-and (combo-operand computer) 7))
      (assoc! :pointer (+ (:pointer computer) 2))))

; jnz
(defmethod step 3
  [computer]
  (if-not (zero? (:a computer))
    (assoc! computer :pointer (literal-operand computer))
    (assoc! computer :pointer (+ (:pointer computer) 2))))

; bxc
(defmethod step 4
  [computer]
  (-> computer
      (assoc! :b (bit-xor (:b computer) (:c computer)))
      (assoc! :pointer (+ (:pointer computer) 2))))

; out
(defmethod step 5
  [computer]
  (-> computer
      (assoc! :output (conj (:output computer) (bit-and (combo-operand computer) 7)))
      (assoc! :pointer (+ (:pointer computer) 2))))

; bdv
(defmethod step 6
  [computer]
  (-> computer
      (assoc! :b (bit-shift-right (:a computer) (combo-operand computer)))
      (assoc! :pointer (+ (:pointer computer) 2))))

; cdv
(defmethod step 7
  [computer]
  (-> computer
      (assoc! :c (bit-shift-right (:a computer) (combo-operand computer)))
      (assoc! :pointer (+ (:pointer computer) 2))))

(defn run [computer]
  (->> computer
       transient
       (iterate step)
       (drop-while #(< (:pointer %) (count (:program computer))))
       first
       persistent!))

(defn part-1 [input]
  (let [computer (parse-input input)]
    (->> computer
         run
         :output
         (str/join ","))))

(defn part-2 [steps]
  (loop [[instruction & program] (reverse [2 4 1 2 7 5 0 3 4 7 1 7 5 5 3 0])
         a' 0
         #_#_steps steps]
    (if (or (nil? instruction) (zero? steps))
      a'
      (recur program
             (some (fn [n]
                     (let [a n
                           b a
                           b (bit-xor b 2)
                           c (bit-shift-right a b)
                           a (bit-shift-right a 3)
                           b (bit-xor b c)
                           b (bit-xor b 7)
                           out (bit-and b 7)]
                       (when (and (<= a' a (bit-shift-left a' 3)) (= instruction out))
                         n)))
                   (iterate inc a'))
             #_(dec steps)))))
