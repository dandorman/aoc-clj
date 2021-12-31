(ns aoc.y2021.d24
  (:require [clojure.math.combinatorics :as combo]
            [clojure.string :as str]))

(defn parse-cmd [line]
  (let [[op a b] (re-seq #"\S+" line)
        b (when b (if (re-matches #"-?\d+" b) (Long/parseLong b) (keyword b)))]
    (cond-> [(keyword op) (keyword a)]
            b (conj b))))

(defn parse-input [input]
  (->> input
       str/split-lines
       (map parse-cmd)))

(defmulti cmd (fn [[op] _] op))

(defmethod cmd :inp
  [[_ a] {:keys [input] :as state}]
  (let [[val & input] input]
    (-> state
        (assoc-in [:vars a] val)
        (assoc :input input))))

(defmethod cmd :add
  [[_ a b] {:keys [vars] :as state}]
  (let [aa (get vars a 0)
        bb (if (keyword? b) (get vars b 0) b)]
    (-> state
        (assoc-in [:vars a] (+ aa bb)))))

(defmethod cmd :mul
  [[_ a b] {:keys [vars] :as state}]
  (let [aa (get vars a 0)
        bb (if (keyword? b) (get vars b 0) b)]
    (-> state
        (assoc-in [:vars a] (* aa bb)))))

(defmethod cmd :div
  [[_ a b] {:keys [vars] :as state}]
  (let [aa (get vars a 0)
        bb (if (keyword? b) (get vars b 0) b)]
    (-> state
        (assoc-in [:vars a] (quot aa bb)))))

(defmethod cmd :mod
  [[_ a b] {:keys [vars] :as state}]
  (let [aa (get vars a 0)
        bb (if (keyword? b) (get vars b 0) b)]
    (-> state
        (assoc-in [:vars a] (mod aa bb)))))

(defmethod cmd :eql
  [[_ a b] {:keys [vars] :as state}]
  (let [aa (get vars a 0)
        bb (if (keyword? b) (get vars b 0) b)
        result (if (= aa bb) 1 0)]
    (-> state
        (assoc-in [:vars a] result))))

(defn prog [state cmds]
  (reduce (fn [state c]
            #_(println (:vars state) c)
            (cmd c state))
          state
          cmds))

(defn wot [n]
  (mapv #(- (long %) 48) (str n)))

(comment
  (let [cmds (parse-input (data/input 2021 24))
        n (wot 13579246899999)]
    (prog {:input n} cmds)))

(comment
  (require '[clojure.math.combinatorics :as combo])

  (count
    (apply combo/cartesian-product (repeat 6 (range 1 9)))))

; 456976
(comment
  (let [cmds (partition 18 (parse-input (data/input 2021 24)))
        n 6
        base-input []
        cmds (apply concat (take n cmds))
        inputs (apply combo/cartesian-product (repeat (- n (count base-input)) (range 1 10)))
        inputs (map #(concat base-input %) inputs)]
    (->> inputs
         (into
           []
           (comp
             (map (juxt identity #(prog {:input %} cmds)))
             (filter #(< (get-in % [1 :vars :z]) 456976))))
         (def ok)))

  ((fnil conj []) nil 1)

  (def woot nil)

  (alter-var-root #'woot (constantly :rad))

  (let [cmds (partition 18 (parse-input (data/input 2021 24)))]
    (loop [digits+state [[[] {}]]]
      (let [n (count (ffirst digits+state))]
        (if (< n 14)
          (let [step-cmds (nth cmds n)]
            (recur
              (for [[digits state] digits+state
                    digit (range 1 10)
                    :let [state' (prog (assoc state :input [digit]) step-cmds)]
                    :when (< (get-in state' [:vars :z]) 456976)]
                [(conj digits digit) state'])))
          (do
            (alter-var-root #'woot (constantly digits+state))
            nil)))))

  (def nifty (->> woot
                  (filter #(zero? (get-in % [1 :vars :z])))))

  (count nifty)

  (reduce-kv #(assoc %1 %2 (count %3)) (sorted-map) (group-by #(get-in % [1 :vars :z]) ok))

  (comment
    (let [cmds (parse-input (data/input 2021 24))]
      (->> (range 99999999999999 (dec 11111111111111) -1)
           (filter (fn [n]
                     (let [state {:input (wot n)}
                           {{z :z} :vars} (prog state cmds)]
                       (zero? z))))
           first)))

  (comment
    (let [cmds (parse-input (data/input 2021 24))]
      (->> (range 99999999999999 (dec 11111111111111) -1)
           (filter (fn [n]
                     (let [state {:input (wot n)}
                           {{z :z} :vars} (prog state cmds)]
                       (zero? z))))
           first)))

  (def example-input
    "inp w
  add z w
  mod z 2
  div w 2
  add y w
  mod y 2
  div w 2
  add x w
  mod x 2
  div w 2
  mod w 2"))

(defn a []
  (for [input (apply combo/cartesian-product (repeat 4 (range 1 10)))
        :let [z (-> (nth input 0)
                    inc
                    ; step 2
                    (* 26)
                    (+ (nth input 1) 9)
                    ; step 3
                    (* 26)
                    (+ (nth input 2) 11))
              z-mod (mod z 26)]
        :when (= (nth input 3) (- z-mod 13))]
    [(vec input) (quot z 26)]))

(defn b [[digits z]]
  (for [input (apply combo/cartesian-product (repeat 3 (range 1 10)))
        :let [z (-> z
                    ; step 5
                    (* 26)
                    (+ (nth input 0) 6)
                    ; step 6
                    (* 26)
                    (+ (nth input 1) 13))
              z-mod (mod z 26)]
        :when (= (nth input 2) (- z-mod 14))]
    [(into digits input) (quot z 26)]))

(defn c [[digits z]]
  (for [input (apply combo/cartesian-product (repeat 2 (range 1 10)))
        :let [z (-> z
                    ; step 8
                    (* 26)
                    (+ (nth input 0) 5))
              z-mod (mod z 26)]
        :when (= (nth input 1) (- z-mod 8))]
    [(into digits input) (quot z 26)]))

(defn d [[digits z]]
  (for [input (apply combo/cartesian-product (repeat 2 (range 1 10)))
        :let [z (-> z
                    ; step 10
                    (* 26)
                    (+ (nth input 0) 2))
              z-mod (mod z 26)]
        :when (= (nth input 1) (- z-mod 9))]
    [(into digits input) (quot z 26)]))

(defn e [[digits z]]
  (for [[w x y :as input] (apply combo/cartesian-product (repeat 3 (range 1 10)))
        :let [[aa bb] ((juxt quot mod) z 26)]
        :when (= w (- bb 11))
        :let [[cc dd] ((juxt quot mod) aa 26)]
        :when (= x (- dd 6))
        :let [[ee ff] ((juxt quot mod) cc 26)]
        :when (= y (- ff 5))]
    [(into digits input) ee]))

;96979989692495
(defn part-1 []
  (->> (a)
       (mapcat b)
       (mapcat c)
       (mapcat d)
       (mapcat e)
       last))

;51316214181141
(defn part-2 []
  (->> (a)
       (mapcat b)
       (mapcat c)
       (mapcat d)
       (mapcat e)
       first))
