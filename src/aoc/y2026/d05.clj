(ns aoc.y2026.d05
  (:require
    [aoc.util :as u]
    [clojure.set :as set]
    [clojure.string :as str]
    [net.cgrand.xforms :as x]))

(defn parse-button [input]
  (let [input' (subs input 1 (dec (count input)))]
    (if-let [[_ operator digit] (re-matches #"([/*])?(\d)" input')]
      (let [digit (Long/parseLong digit)]
        (case operator
          "*" {:op :mult :args [digit]}
          "/" {:op :div :args [digit]}
          {:op :app :args [digit]}))
      (if-let [[_ digit-a digit-b] (re-matches #"(\d)->(\d)" input')]
        (let [digit-a (Long/parseLong digit-a)
              digit-b (Long/parseLong digit-b)]
          {:op :rep :args [digit-a digit-b]})
        (case input'
          "oct" {:op :oct}
          "bksp" {:op :bksp}
          (throw (ex-info "unrecognized button" {:input input})))))))

(defn parse-input [input]
  (-> input
      (str/split #"\s+")
      (->> (mapv parse-button))))

(defmulti push-button* :op)

(defmethod push-button* :app
  [{[digit] :args} number]
  (if (zero? number)
    digit
    (-> number (* 10) (+ digit))))

(defmethod push-button* :mult
  [{[digit] :args} number]
  (* number digit))

(defmethod push-button* :div
  [{[digit] :args} number]
  (quot number digit))

(defmethod push-button* :rep
  [{[find replace] :args} number]
  (->> number
       u/digits
       (mapv #(if (= find %) replace %))
       u/digits->long))

(defmethod push-button* :oct
  [_ number]
  (Long/parseLong (Long/toString number 8)))

(defmethod push-button* :bksp
  [_ number]
  (if (zero? number)
    0
    (quot number 10)))

(defn push-button [button number]
  (let [result (push-button* button number)]
    (if (< result 10000)
      result
      number)))

(defn push-buttons [buttons {:keys [at seen]}]
  (let [at' (into #{} (x/for [number at
                              button buttons]
                        (push-button button number)))
        seen' (set/union seen at)
        at' (set/difference at' seen')]
    {:at at' :seen seen'}))

(defn part-1 [input]
  (let [buttons (parse-input input)]
    (->> {:at #{0} :seen #{}}
         (iterate (partial push-buttons buttons))
         (drop 3)
         first
         ((juxt :at :seen))
         (apply set/union)
         (reduce +))))

(defn part-2 [input]
  (let [buttons (parse-input input)]
    (->> {:at #{0} :seen #{}}
         (iterate (partial push-buttons buttons))
         (drop-while #(not (empty? (:at %))))
         first
         :seen
         (reduce +))))
